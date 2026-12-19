package nolelamphim.vercel.app.model

enum class TopicSource { VSMOV, KKPHIM, NGUONC, SEARCH }

data class MovieTopic(
    val slug: String,
    val title: String,
    val source: TopicSource = TopicSource.VSMOV,
    val keyword: String? = null,
    val country: String? = null,
) {
    val route get() = "topic-$slug"
}

private fun search(slug: String, name: String, query: String = name) =
    MovieTopic(slug, name, TopicSource.SEARCH, query)

private fun kk(slug: String, name: String) = MovieTopic(slug, name, TopicSource.KKPHIM)
private fun nc(slug: String, name: String) = MovieTopic(slug, name, TopicSource.NGUONC)

// Editorial groups, independent of server-side popularity rankings.
val topicGroups = linkedMapOf(
    "Nổi bật" to listOf(
        search("marvel", "Marvel"),
        MovieTopic("anime", "Anime Nhật", country = "nhat-ban"),
        kk("tre-em", "Thiếu nhi"),
        MovieTopic("hoat-hinh", "Hoạt hình"),
        nc("gia-dinh", "Gia đình"),
        MovieTopic("tinh-yeu-ngot-ngao", "Tình yêu ngọt ngào"),
    ),
    "Loạt phim" to listOf(
        search("harry-potter", "Harry Potter"),
        search("batman", "Batman"),
        search("spider-man", "Người Nhện", "Spider-Man"),
        search("star-wars", "Star Wars"),
        search("avengers", "Avengers"),
        search("one-piece", "One Piece"),
    ),
    "Tuổi thơ" to listOf(
        search("doraemon", "Doraemon"),
        search("pokemon", "Pokémon", "Pokemon"),
        search("conan", "Thám tử Conan", "Detective Conan"),
        MovieTopic("thieu-nhi", "Phim thiếu nhi"),
        MovieTopic("tinh-ban", "Tình bạn"),
        nc("phieu-luu", "Phiêu lưu"),
    ),
    "Cảm xúc" to listOf(
        MovieTopic("hai", "Hài hước"),
        MovieTopic("lang-man", "Lãng mạn"),
        MovieTopic("thanh-xuan", "Thanh xuân"),
        MovieTopic("hoc-duong", "Học đường"),
        MovieTopic("hon-nhan", "Hôn nhân"),
        kk("tam-ly", "Tâm lý"),
    ),
    "Kịch tính" to listOf(
        nc("hanh-dong", "Hành động"),
        nc("kinh-di", "Kinh dị"),
        kk("bi-an", "Bí ẩn"),
        kk("hinh-su", "Hình sự"),
        MovieTopic("tra-thu", "Trả thù"),
        MovieTopic("xa-hoi-den", "Xã hội đen"),
    ),
    "Kỳ ảo" to listOf(
        MovieTopic("co-trang", "Cổ trang"),
        MovieTopic("kiem-hiep", "Kiếm hiệp"),
        MovieTopic("tien-hiep", "Tiên hiệp"),
        kk("than-thoai", "Thần thoại"),
        nc("khoa-hoc-vien-tuong", "Khoa học viễn tưởng"),
        MovieTopic("vo-thuat", "Võ thuật"),
    ),
    "Khám phá" to listOf(
        kk("phim-ngan", "Phim ngắn"),
        kk("kinh-dien", "Kinh điển"),
        MovieTopic("tieu-thuyet-chuyen-the", "Từ trang sách"),
        kk("am-nhac", "Âm nhạc"),
        kk("the-thao", "Thể thao"),
        kk("tai-lieu", "Tài liệu"),
    ),
)

val topicsByRoute = topicGroups.values.flatten().associateBy { it.route }
