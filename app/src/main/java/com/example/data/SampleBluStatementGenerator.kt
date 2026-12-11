package com.example.data

object SampleBluStatementGenerator {

    fun createSampleStatement(): BluExcelParser.ParsedStatement {
        val meta = BluAccountMeta(
            owner = "عارف کیانی",
            branch = "بلوبانک (بانک سامان - تهران)",
            openDate = "1401/04/18",
            sheba = "IR480560611828005412987301",
            period = "1404/07/01 تا 1404/09/20",
            initialBalance = 185_000_000L, // 18.5M Toman
            finalBalance = 462_358_000L,   // 46.235M Toman
            avgBalance = 348_900_000L,     // 34.89M Toman
            isEmpty = false,
            fileName = "نمونه_صورتحساب_بلوبانک.xlsx"
        )

        val rawList = listOf(
            RawTransaction(
                id = 1,
                date = "1404/09/20 19:42:15",
                doc = "98451201",
                desc = "دریافت پایا از شبا IR550570021180012345678001 بنام: شرکت فناوری داده پردازان نوین ش م: 14040920114",
                type = "دریافت پایا",
                deposit = 240_000_000L,
                withdraw = 0L,
                balance = 462_358_000L
            ),
            RawTransaction(
                id = 2,
                date = "1404/09/19 14:25:10",
                doc = "98449012",
                desc = "انتقال وجه به کارت شماره: 6219861912348876 بنام: امرالله کیان مهر از درگاه بلوبانک",
                type = "انتقال به کارت",
                deposit = 0L,
                withdraw = 45_000_000L,
                balance = 222_358_000L
            ),
            RawTransaction(
                id = 3,
                date = "1404/09/19 14:25:11",
                doc = "98449013",
                desc = "برداشت بابت کارمزد انتقال وجه شتابی کارت به کارت",
                type = "کارمزد",
                deposit = 0L,
                withdraw = 13_200L,
                balance = 267_358_000L
            ),
            RawTransaction(
                id = 4,
                date = "1404/09/18 21:10:44",
                doc = "98441008",
                desc = "خرید کالا و خدمات از اینترنت 77412 دیجی کالا ش م: 882341",
                type = "خرید اینترنتی",
                deposit = 0L,
                withdraw = 32_500_000L,
                balance = 267_371_200L
            ),
            RawTransaction(
                id = 5,
                date = "1404/09/16 11:08:30",
                doc = "98432119",
                desc = "انتقال به سپرده شماره سپرده: 8845120091 بنام: سارا پاک نژادی از درگاه بلوبانک",
                type = "انتقال به سپرده",
                deposit = 0L,
                withdraw = 28_000_000L,
                balance = 299_871_200L
            ),
            RawTransaction(
                id = 6,
                date = "1404/09/14 17:55:02",
                doc = "98421550",
                desc = "دریافت پل از شبا IR120560084500112233445566 بنام: محمدرضا رضایی نژاد",
                type = "دریافت پل",
                deposit = 85_000_000L,
                withdraw = 0L,
                balance = 327_871_200L
            ),
            RawTransaction(
                id = 7,
                date = "1404/09/12 20:15:39",
                doc = "98410982",
                desc = "خرید کالا و خدمات از پایانه فروش 992014 هایپراستار باکری ش م: 551209",
                type = "خرید از فروشگاه",
                deposit = 0L,
                withdraw = 18_400_000L,
                balance = 242_871_200L
            ),
            RawTransaction(
                id = 8,
                date = "1404/09/10 09:30:12",
                doc = "98399044",
                desc = "انتقال وجه به کارت شماره: 6037997544112233 بنام: امرالله کیان مهر از درگاه بلوبانک",
                type = "انتقال به کارت",
                deposit = 0L,
                withdraw = 35_000_000L,
                balance = 261_271_200L
            ),
            RawTransaction(
                id = 9,
                date = "1404/09/10 09:30:13",
                doc = "98399045",
                desc = "برداشت بابت کارمزد انتقال وجه شتابی",
                type = "کارمزد",
                deposit = 0L,
                withdraw = 10_800L,
                balance = 296_271_200L
            ),
            RawTransaction(
                id = 10,
                date = "1404/09/07 16:40:00",
                doc = "98381230",
                desc = "دریافت از کارت شماره: 6037691955443322 بنام: علی اکبر احمدی پور از درگاه بلوبانک",
                type = "دریافت از کارت",
                deposit = 62_000_000L,
                withdraw = 0L,
                balance = 296_282_000L
            ),
            RawTransaction(
                id = 11,
                date = "1404/09/05 13:18:22",
                doc = "98370511",
                desc = "برداشت بابت خرید بسته اینترنتی همراه اول از درگاه بلوبانک",
                type = "اینترنت",
                deposit = 0L,
                withdraw = 1_450_000L,
                balance = 234_282_000L
            ),
            RawTransaction(
                id = 12,
                date = "1404/09/03 18:04:50",
                doc = "98360190",
                desc = "انتقال وجه به کارت شماره: 6104337811229900 بنام: سارا پاکنژادی از درگاه بلوبانک",
                type = "انتقال به کارت",
                deposit = 0L,
                withdraw = 19_500_000L,
                balance = 235_732_000L
            ),
            RawTransaction(
                id = 13,
                date = "1404/09/01 10:12:05",
                doc = "98350011",
                desc = "پرداخت قبض برق شناسه قبض 445120991 از درگاه بلوبانک",
                type = "قبض",
                deposit = 0L,
                withdraw = 2_850_000L,
                balance = 255_232_000L
            ),
            RawTransaction(
                id = 14,
                date = "1404/08/25 15:20:00",
                doc = "98311004",
                desc = "دریافت پایا از شبا IR550570021180012345678001 بنام: شرکت فناوری داده پردازان نوین ش م: 14040825090",
                type = "دریافت پایا",
                deposit = 210_000_000L,
                withdraw = 0L,
                balance = 258_082_000L
            ),
            RawTransaction(
                id = 15,
                date = "1404/08/18 22:05:19",
                doc = "98290041",
                desc = "خرید کالا و خدمات از اینترنت 55129 اسنپ فود ش م: 332100",
                type = "خرید اینترنتی",
                deposit = 0L,
                withdraw = 6_918_000L,
                balance = 48_082_000L
            ),
            RawTransaction(
                id = 16,
                date = "1404/08/10 12:30:40",
                doc = "98245012",
                desc = "انتقال به سپرده شماره سپرده: 8899001122 بنام: عارف کیانی از درگاه بلوبانک",
                type = "انتقال به سپرده",
                deposit = 0L,
                withdraw = 50_000_000L,
                balance = 55_000_000L
            ),
            RawTransaction(
                id = 17,
                date = "1404/07/22 16:45:00",
                doc = "98190023",
                desc = "دریافت ساتنا از شبا IR820540105580009876543210 بنام: محمدرضا رضایی نژاد ش م: 1404072288",
                type = "دریافت ساتنا",
                deposit = 120_000_000L,
                withdraw = 0L,
                balance = 105_000_000L
            ),
            RawTransaction(
                id = 18,
                date = "1404/07/05 11:15:00",
                doc = "98110005",
                desc = "انتقال وجه به کارت شماره: 6273531188776655 بنام: امرالله کیان مهر از درگاه بلوبانک",
                type = "انتقال به کارت",
                deposit = 0L,
                withdraw = 40_000_000L,
                balance = 145_000_000L
            )
        )

        return BluExcelParser.ParsedStatement(meta = meta, transactions = rawList)
    }
}
