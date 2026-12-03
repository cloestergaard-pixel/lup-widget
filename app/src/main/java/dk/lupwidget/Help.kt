package dk.lupwidget

/** Vejledningen vises i appen (knappen VEJLEDNING). */
object Help {
    val sections: List<Pair<String, String>> = listOf(
        "Hvad kan Lup?" to
            "Lup forstørrer det, du fører fingeren hen over. Når luppen er tændt, kan du føre fingeren rundt på skærmen, og så vises en stor forstørrelse af det område, der er lige over fingeren. " +
            "Appen kan også sige højt, hvad den ser i luppen, fx navnet på en app på startskærmen.\n\n" +
            "Du tænder og slukker luppen med en widget på hjemmeskærmen eller med knappen i appen.",

        "1. Installér appen" to
            "1. Åbn download-linket i Chrome på din Android-telefon.\n" +
            "2. Tryk Hent, og tryk på Åbn, når filen er hentet. Du kan også finde den i appen Filer under Overførsler.\n" +
            "3. Hvis telefonen siger, at installation ikke er tilladt, så tryk Indstillinger, og slå Tillad fra denne kilde til for Chrome. Gå tilbage og tryk Installer.\n" +
            "4. Senere opdateringer kan installeres oven på denne uden at afinstallere først.",

        "2. Slå tilgængelighedstjenesten til" to
            "For at kunne forstørre og læse skærmen skal Lup være slået til som tilgængelighedstjeneste. Det gør du kun én gang:\n\n" +
            "1. Tryk på SLÅ TJENESTEN TIL i appen. Telefonens tilgængelighedsindstillinger åbner.\n" +
            "2. Find Lup på listen (kan ligge under Installerede apps eller Downloadede apps).\n" +
            "3. Slå Lup til, og tryk Tillad.\n\n" +
            "Hvis telefonen siger, at indstillingen er begrænset (nyere Android, for apps der ikke er hentet i Play Butik): gå til telefonens Indstillinger, Apps, Lup. " +
            "Tryk på de tre prikker øverst til højre, og vælg Tillad begrænsede indstillinger. Gå så tilbage og slå tjenesten til.",

        "3. Tilføj widgetten" to
            "1. Hold fingeren på en tom plads på hjemmeskærmen.\n" +
            "2. Tryk på Widgets.\n" +
            "3. Find Lup, og træk widgetten ud på skærmen. Gør den gerne stor ved at trække i kanten.\n\n" +
            "Knappen viser LUP FRA (gul) eller LUP TIL (grøn). Tryk på den for at skifte.",

        "4. Brug luppen" to
            "Når luppen er tændt, får skærmen en gul kant, og der er en rød bjælke i bunden, hvor der står SLUK LUP.\n\n" +
            "• Før fingeren hen over skærmen. En stor lup vises over fingeren og viser forstørrelsen af området lige over fingeren. En gul ramme på skærmen viser, hvilket område der forstørres.\n" +
            "• Slip fingeren, så forsvinder luppen igen.\n" +
            "• Er tale slået til, siger appen, hvad der er i luppen, fx navnet på en app. Navnet vises også i luppen.\n" +
            "• Tryk på den røde bjælke SLUK LUP, eller på widgetten, for at slukke.\n\n" +
            "Vigtigt: Mens luppen er tændt, bruger du fingeren til at udforske. Du kan ikke trykke på apps, før du slukker luppen. Er der brug for at åbne en app, så sluk luppen først.",

        "5. Indstillinger" to
            "• Forstørrelse: 2 til 8 gange.\n" +
            "• Størrelse på luppen: lille, mellem eller stor.\n" +
            "• Forstør lige over fingeren (så fingeren ikke skjuler det) eller under fingeren.\n" +
            "• Tale til eller fra.\n" +
            "• Lyd og vibration ved tryk.",

        "6. Begrænsninger" to
            "• Billedet i luppen kræver Android 11 eller nyere. På ældre telefoner vises kun navnet på det, der er under fingeren.\n" +
            "• Nogle skærme, fx bank-apps og visse streaming-apps, må ikke forstørres, og her vises luppen sort.\n" +
            "• Appen læser navne ud fra det, andre apps fortæller telefonen om deres knapper. Hvis en app ikke giver navne, fortæller Lup appens navn i stedet.\n" +
            "• Taleoplæsningen kræver en dansk stemme. Hent dansk under telefonens indstillinger for tekst-til-tale.\n\n" +
            "Appen er lavet efter dine ønsker og er ikke fra Google eller telefonens producent."
    )
}
