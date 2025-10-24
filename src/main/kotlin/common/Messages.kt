package com.example.common

object Messages {
    val welcomeToBot: String = """
        |👋 Assalomu alaykum!
        |
        |Sizni "Uchqorgon (qogay) — Toshkent" yo'nalishidagi taksi va pochta botimizga xush kelibsiz.
        |
        |Quyidagi bo'limlardan birini tanlang 👇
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
    const val chooseRouteForDelivery: String = "Pochtani qaysi yo‘nalish bo‘yicha yubormoqchisiz? \uD83D\uDCE6"
    const val chooseRouteForPassenger: String = "Yo‘nalishni tanlang \uD83D\uDE95"

    val channelTextDeliveryItem: String = """
        |Yangi pochta yetkazish: telefon {phone}
        |Yo'nalish: {route}
        """.trimMargin()
    val channelTextBooking: String = """
        |Yangi joy band qilindi: telefon {phone}
        |Odamlar soni: {people}
        |Yo'nalish: {route}
    """.trimMargin()
}
