package nolelamphim.vercel.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import nolelamphim.vercel.app.data.remote.MovieApi
import nolelamphim.vercel.app.data.remote.MultiSourceService
import nolelamphim.vercel.app.data.remote.dto.MovieDetailDto
import nolelamphim.vercel.app.data.remote.dto.MovieListResponse
import nolelamphim.vercel.app.data.remote.dto.MovieSummaryDto
import nolelamphim.vercel.app.data.remote.dto.ServerDto
import nolelamphim.vercel.app.data.stream.StreamUrlResolver
import nolelamphim.vercel.app.model.Episode
import nolelamphim.vercel.app.model.EpisodeServer
import nolelamphim.vercel.app.model.Movie
import nolelamphim.vercel.app.model.MovieDetail
import nolelamphim.vercel.app.model.MovieTopic
import nolelamphim.vercel.app.model.TopicSource

class MovieRepository(
    private val api: MovieApi,
    private val multiSourceService: MultiSourceService? = null,
) {

    suspend fun latest(page: Int = 1): List<Movie> =
        api.latest(page).items.map { it.toMovie() }

    suspend fun byCategory(categorySlug: String, page: Int = 1): List<Movie> =
        api.byCategory(categorySlug, page).items.map { it.toMovie() }

    suspend fun filtered(
        category: String? = null,
        country: String? = null,
        year: Int? = null,
        page: Int = 1,
    ): List<Movie> =
        api.filtered(category, country, year, page).items.map { it.toMovie() }

    suspend fun search(keyword: String, page: Int = 1): List<Movie> =
        searchPage(keyword, page).movies

    suspend fun latestPage(page: Int = 1): MoviePage =
        api.latest(page).toPage(page)

    suspend fun byCategoryPage(categorySlug: String, page: Int = 1): MoviePage =
        api.byCategory(categorySlug, page).toPage(page)

    suspend fun topicPage(topic: MovieTopic, page: Int): MoviePage = when (topic.source) {
        TopicSource.VSMOV -> api.genre(
            if (topic.slug == "anime") "hoat-hinh" else topic.slug, topic.country, page
        ).toPage(page)
        TopicSource.KKPHIM -> checkNotNull(multiSourceService).kkTopic(topic.slug, page)
        TopicSource.NGUONC -> checkNotNull(multiSourceService).ncTopic(topic.slug, page)
        TopicSource.SEARCH -> franchisePage(topic, page)
    }

    private suspend fun franchisePage(topic: MovieTopic, page: Int): MoviePage = coroutineScope {
        val keyword = checkNotNull(topic.keyword)
        val requests = buildList<suspend () -> MoviePage> {
            add { api.search(keyword, page).toPage(page) }
            multiSourceService?.let { service ->
                add { service.kkTopic(topic.slug, page, keyword) }
                add { service.ncTopic(topic.slug, page, keyword) }
            }
        }
        val results = requests.map { request ->
            async {
                try {
                    request()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
            }
        }.mapNotNull { it.await() }
        check(results.isNotEmpty()) { "Không tải được phim theo chủ đề" }

        // Match whole words so "Marvelous Woman" does not appear in Marvel.
        val terms = listOf(keyword, topic.title).map { " ${MultiSourceService.normalizeTitle(it)} " }
        val movies = results.flatMap { it.movies }.filter { movie ->
            val names = " ${MultiSourceService.normalizeTitle(movie.name + " " + movie.originName + " " + movie.slug)} "
            terms.any { it in names }
        }.distinctBy { it.slug }.distinctBy {
            MultiSourceService.normalizeTitle(it.originName.ifBlank { it.name }) to it.year
        }
        MoviePage(movies, page, results.maxOf { it.totalPages }, results.sumOf { it.totalItems })
    }

    suspend fun filteredPage(
        category: String? = null,
        country: String? = null,
        year: Int? = null,
        page: Int = 1,
    ): MoviePage =
        api.filtered(category, country, year, page).toPage(page)

    suspend fun searchPage(keyword: String, page: Int = 1): MoviePage {
        val basePage = try {
            api.search(keyword, page).toPage(page)
        } catch (_: Exception) {
            MoviePage(emptyList(), page, 1, 0)
        }

        if (page > 1) return basePage

        val altMovies = try {
            multiSourceService?.searchAlternativeSources(keyword).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        if (altMovies.isEmpty()) return basePage

        val combinedMovies = (basePage.movies + altMovies)
            .distinctBy { it.slug }

        return basePage.copy(
            movies = combinedMovies,
            totalItems = basePage.totalItems + altMovies.size,
        )
    }

    suspend fun relatedMovies(slug: String, categorySlug: String?): List<Movie> {
        if (categorySlug.isNullOrBlank()) return emptyList()
        return byCategoryPage(categorySlug).movies.filterNot { it.slug == slug }
    }

    suspend fun detail(slug: String): MovieDetail {
        val vsDetail = try {
            val response = api.detail(slug)
            response.movie.toDetail(response.episodes)
        } catch (_: Exception) {
            null
        }

        if (vsDetail == null) {
            // Slug is from KKPhim or NguonC, or VSMov failed: try KKPhim first
            val kkDetail = try {
                multiSourceService?.getKkphimDetailAsMovieDetail(slug)
            } catch (_: Exception) {
                null
            }
            if (kkDetail != null) {
                val altServers = try {
                    multiSourceService?.resolveAlternativeServers(slug, kkDetail.name).orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
                val merged = kkDetail.servers + altServers.filter { it.name.startsWith("NguonC") }
                return kkDetail.copy(servers = merged)
            }

            // Next try NguonC
            val ncDetail = try {
                multiSourceService?.getNguoncDetailAsMovieDetail(slug)
            } catch (_: Exception) {
                null
            }
            if (ncDetail != null) {
                return ncDetail
            }

            throw IllegalStateException("Không tìm thấy thông tin phim từ bất kỳ nguồn nào")
        }

        // VSMov succeeded: enrich with alternative servers (KKPhim HLS VIP + NguonC)
        val altServers = try {
            multiSourceService?.resolveAlternativeServers(slug, vsDetail.name).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        if (altServers.isEmpty()) return vsDetail

        // Merge servers: KKPhim VIP HLS first (fast native m3u8), then VSMov, then NguonC
        val mergedServers = buildList {
            // 1. KKPhim (HLS VIP) servers
            addAll(altServers.filter { it.name.startsWith("KKPhim") })
            // 2. VSMov servers
            addAll(vsDetail.servers)
            // 3. NguonC backup servers
            addAll(altServers.filter { it.name.startsWith("NguonC") })
        }

        return vsDetail.copy(servers = mergedServers)
    }

    /**
     * Resolves an episode's embed URL to a URL a native player can open. Sources that use
     * signed playlists need one extra request to the embed page; everything is best-effort so a
     * failure still yields the plain playlist URL (or null when the source is unknown).
     */
    suspend fun resolveStreamUrl(embedUrl: String): String? {
        val fallback = StreamUrlResolver.resolve(embedUrl) ?: return null
        if (StreamUrlResolver.isMediaUrl(embedUrl)) return fallback

        val pageHtml = try {
            api.embedPage(embedUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        return StreamUrlResolver.signedMasterUrl(pageHtml) ?: fallback
    }

    suspend fun genres(): List<Taxonomy> =
        api.genres().map { Taxonomy(it.name, it.slug) }

    suspend fun countries(): List<Taxonomy> =
        api.countries().map { Taxonomy(it.name, it.slug) }
}

data class Taxonomy(val name: String, val slug: String)

data class MoviePage(
    val movies: List<Movie>,
    val page: Int,
    val totalPages: Int,
    val totalItems: Int,
) {
    val hasMore: Boolean get() = page < totalPages
}

private fun MovieListResponse.toPage(page: Int): MoviePage = MoviePage(
    movies = items.map { it.toMovie() },
    page = page,
    totalPages = pagination.totalPages.coerceAtLeast(page),
    totalItems = pagination.totalItems,
)

private fun MovieSummaryDto.toMovie(): Movie = Movie(
    id = id,
    name = name,
    originName = originName,
    slug = slug,
    posterUrl = posterUrl?.takeIf { it.isNotBlank() },
    thumbUrl = thumbUrl?.takeIf { it.isNotBlank() },
    year = year,
    rating = tmdb?.voteAverage?.toDoubleOrNull() ?: 0.0,
)

private fun MovieDetailDto.toDetail(servers: List<ServerDto>): MovieDetail = MovieDetail(
    id = id,
    name = name,
    originName = originName,
    slug = slug,
    description = content,
    posterUrl = posterUrl?.takeIf { it.isNotBlank() },
    year = year,
    quality = quality?.takeIf { it.isNotBlank() },
    lang = lang?.takeIf { it.isNotBlank() },
    status = status?.takeIf { it.isNotBlank() },
    episodeCurrent = episodeCurrent?.takeIf { it.isNotBlank() },
    episodeTotal = episodeTotal?.takeIf { it.isNotBlank() },
    duration = time?.takeIf { it.isNotBlank() },
    rating = tmdb?.voteAverage?.toDoubleOrNull() ?: 0.0,
    categories = category.map { it.name },
    categorySlugs = category.map { it.slug },
    countries = country.map { it.name },
    actors = actor,
    directors = director,
    servers = servers.map { it.toServer() },
)

private fun ServerDto.toServer(): EpisodeServer = EpisodeServer(
    name = serverName.replace(Regex("\\s+"), " ").trim(),
    episodes = serverData.map {
        Episode(
            name = it.name,
            slug = it.slug,
            embedUrl = it.linkEmbed,
        )
    },
)
