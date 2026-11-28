STEEZ CLIENT - build GitHubbal (nem kell semmit telepíteni)
1. Készíts ingyenes GitHub fiókot, majd: New repository (pl. steez-client).
2. Töltsd fel ennek a zipnek a TARTALMÁT (a .github mappa is kell!). Rejtett mappa: Windowson kapcsold be a "rejtett elemek" megjelenítését.
3. Repó -> Actions fül -> "build" -> megvárod a zöld pipát (2-5 perc).
4. A lefutott buildnél lent az "Artifacts" alatt: steez-client-jar -> letöltés -> kicsomagolás -> a "steez-client-1.0.0.jar" kell (a -sources nem).
5. Tedd a .minecraft/mods mappába a Fabric Loader + Fabric API mellé. Jobb Shift = GUI.

Ha a build pirosra fut: nyisd meg a hibás futást, másold ide a hibaüzenetet, javítom.
A gradle.properties verziói (yarn, loader, fabric api) becsültek: ha "could not resolve" hiba van,
nézd meg a helyes számokat a https://fabricmc.net/develop oldalon és írd át.
