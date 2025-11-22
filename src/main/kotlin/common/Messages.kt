package com.example.common

object Messages {
    val welcomeToBot: String = """
        |Assalomu alaykum! 👋
        |Taksi va pochta botiga xush kelibsiz!
        |Quyidagi bo‘limlardan birini tanlang 👇
    """.trimMargin()

    val contactUs = """
        |Iltimos, siz bilan bog‘lanishimiz uchun telefon raqamingizni yozib yuboring ${"\uD83D\uDCF1"}
        |
        |(Masalan: +99890xxxxxxx | 90xxxxxxx)
    """.trimMargin()

    val thanksForBooking = """
        |Rahmat! ✅
        |Haydovchilar tez orada siz bilan bog‘lanishadi.
    """.trimMargin()

    const val chooseHowManySeats: String = "Necha kishilik joy band qilmoqchisiz? \uD83D\uDC65"
    const val chooseRouteForPassenger: String = "Qayerdan qayerga bormoqchisiz? ✍\uFE0F"
    const val chooseDepartureTime: String = "Ketish sanasi va vaqtini ham yozing ⏰"

    const val chooseRouteForDelivery: String = "Pochtangiz qayerdan qayerga yuboriladi? \uD83D\uDCE6"
    const val chooseDispatchTime: String = "Yuborish sanasi va vaqtini yozing \uD83D\uDD52"
    val channelTextDeliveryItem: String = """
        |Yangi pochta yetkazish: telefon {phone}
        |Yuborish sanasi: {dispatchTime}
        |Yo'nalish: {route}
        """.trimMargin()
    val channelTextBooking: String = """
        |Yangi joy band qilindi: telefon {phone}
        |Odamlar soni: {people}
        |Jo'nash vaqti: {departureTime}
        |Yo'nalish: {route}
    """.trimMargin()
}
