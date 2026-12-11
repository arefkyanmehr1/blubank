package com.example.data

object SampleBluStatementGenerator {

    fun createSampleStatement(): BluExcelParser.ParsedStatement {
        val meta = BluAccountMeta(
            owner = "حساب نمونه بلوبانک",
            branch = "بلوبانک (بانک سامان - تهران)",
            openDate = "1401/04/18",
            sheba = "IR0000000000000000000000",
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
                desc = "دریافت پایا از شبا IR0000000000000000000000 بنام: شرکت آزمایشی نمونه ش م: 0000000001",
                type = "دریافت پایا",
                deposit = 240_000_000L,
                withdraw = 0L,
                balance = 462_358_000L
            ),
            RawTransaction(
                id = 2,
                date = "1404/09/19 14:25:10",
                doc = "98449012",
                desc = "انتقال وجه به کارت شماره: 6219860000000001 بنام: مشتری نمونه ۱ از درگاه بلوبانک",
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
                desc = "خرید کالا و خدمات از اینترنت 77412 فروشگاه آزمایشی آنلاین ش م: 000001",
                type = "خرید اینترنتی",
                deposit = 0L,
                withdraw = 32_500_000L,
                balance = 267_371_200L
            ),
            RawTransaction(
                id = 5,
                date = "1404/09/16 11:08:30",
                doc = "98432119",
                desc = "انتقال به سپرده شماره سپرده: 0000000001 بنام: مشتری نمونه ۲ از درگاه بلوبانک",
                type = "انتقال به سپرده",
                deposit = 0L,
                withdraw = 28_000_000L,
                balance = 299_871_200L
            ),
            RawTransaction(
                id = 6,
                date = "1404/09/14 17:55:02",
                doc = "98421550",
                desc = "دریافت پل از شبا IR0000000000000000000000 بنام: مشتری نمونه ۳",
                type = "دریافت پل",
                deposit = 85_000_000L,
                withdraw = 0L,
                balance = 327_871_200L
            ),
            RawTransaction(
                id = 7,
                date = "1404/09/12 20:15:39",
                doc = "98410982",
                desc = "خرید کالا و خدمات از پایانه فروش 992014 فروشگاه آزمایشی ش م: 000002",
                type = "خرید از فروشگاه",
                deposit = 0L,
                withdraw = 18_400_000L,
                balance = 242_871_200L
            ),
            RawTransaction(
                id = 8,
                date = "1404/09/10 09:30:12",
                doc = "98399044",
                desc = "انتقال وجه به کارت شماره: 6037990000000002 بنام: مشتری نمونه ۱ از درگاه بلوبانک",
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
                desc = "دریافت از کارت شماره: 6037690000000004 بنام: مشتری نمونه ۴ از درگاه بلوبانک",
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
                desc = "انتقال وجه به کارت شماره: 6104330000000003 بنام: مشتری نمونه ۲ از درگاه بلوبانک",
                type = "انتقال به کارت",
                deposit = 0L,
                withdraw = 19_500_000L,
                balance = 235_732_000L
            ),
            RawTransaction(
                id = 13,
                date = "1404/09/01 10:12:05",
                doc = "98350011",
                desc = "پرداخت قبض برق شناسه قبض 000000001 از درگاه بلوبانک",
                type = "قبض",
                deposit = 0L,
                withdraw = 2_850_000L,
                balance = 255_232_000L
            ),
            RawTransaction(
                id = 14,
                date = "1404/08/25 15:20:00",
                doc = "98311004",
                desc = "دریافت پایا از شبا IR0000000000000000000000 بنام: شرکت آزمایشی نمونه ش م: 0000000002",
                type = "دریافت پایا",
                deposit = 210_000_000L,
                withdraw = 0L,
                balance = 258_082_000L
            ),
            RawTransaction(
                id = 15,
                date = "1404/08/18 22:05:19",
                doc = "98290041",
                desc = "خرید کالا و خدمات از اینترنت 55129 سرویس آزمایشی غذا ش م: 000003",
                type = "خرید اینترنتی",
                deposit = 0L,
                withdraw = 6_918_000L,
                balance = 48_082_000L
            ),
            RawTransaction(
                id = 16,
                date = "1404/08/10 12:30:40",
                doc = "98245012",
                desc = "انتقال به سپرده شماره سپرده: 0000000002 بنام: حساب نمونه بلوبانک از درگاه بلوبانک",
                type = "انتقال به سپرده",
                deposit = 0L,
                withdraw = 50_000_000L,
                balance = 55_000_000L
            ),
            RawTransaction(
                id = 17,
                date = "1404/07/22 16:45:00",
                doc = "98190023",
                desc = "دریافت ساتنا از شبا IR0000000000000000000000 بنام: مشتری نمونه ۳ ش م: 0000000003",
                type = "دریافت ساتنا",
                deposit = 120_000_000L,
                withdraw = 0L,
                balance = 105_000_000L
            ),
            RawTransaction(
                id = 18,
                date = "1404/07/05 11:15:00",
                doc = "98110005",
                desc = "انتقال وجه به کارت شماره: 6273530000000005 بنام: مشتری نمونه ۱ از درگاه بلوبانک",
                type = "انتقال به کارت",
                deposit = 0L,
                withdraw = 40_000_000L,
                balance = 145_000_000L
            )
        )

        return BluExcelParser.ParsedStatement(meta = meta, transactions = rawList)
    }
}
