package com.tolstykh.blindduel.data

/** Cosmetic Settings-screen choice for the player's own outgoing projectile trail — a bare
 * identity enum (no Android/Compose types) so the data layer that persists it stays
 * framework-free, matching [AppPreferencesRepository]'s existing primitive-only settings. The
 * actual [androidx.compose.ui.graphics.Color] mapping lives in `ui/theme` as an extension
 * property, kept out of this layer entirely. */
enum class TrailTheme(val displayName: String) {
    /** Follows the active [ColorTheme]'s accent — the default. */
    MATCH("Match"),
    VIOLET("Violet"),
    EMBER("Ember"),
    MINT("Mint"),
}

/** Cosmetic Settings-screen choice for the ambient particle backdrop — see [TrailTheme]'s doc
 * for why this stays a bare identity enum here. */
enum class ParticleTheme(val displayName: String) {
    /** Follows the active [ColorTheme]. Keeps its original stored name from before color schemes
     * existed, when it was the only "default" look. */
    CLASSIC("Match"),
    DUSK("Dusk"),
    NEON("Neon"),
}

/** Whole-app color scheme. Bare identity enum, same reasoning as [TrailTheme]; the colors (one
 * dark and one light variant each) live in `ui/theme`. Local-only, never sent to the opponent. */
enum class ColorTheme(val displayName: String) {
    NEBULA("Nebula"),
    SUNSET("Sunset"),
    ABYSS("Abyss"),
    GROVE("Grove"),
    SYNTHWAVE("Synthwave"),
    INK("Ink"),
}

/** The player's chosen character, shown to both players. [id] is persisted AND sent over the wire
 * (GameMessage.Hello.avatarId), so it must stay stable even if an entry is renamed. */
enum class Avatar(val id: String, val displayName: String, val tagline: String) {
    ATOM("atom", "Atom", "Never sits still"),
    CAT("cat", "Cat", "Shivers, judges you"),
    OWL("owl", "Owl", "Sees all, blinks slowly"),
    JELLYFISH("jellyfish", "Jellyfish", "Glows in the deep"),
    GHOST("ghost", "Ghost", "Now you see me"),
    PLANET("planet", "Planet", "Has its own moon"),
    SLIME("slime", "Slime", "Boing"),
    ROBOT("robot", "Robot", "Occasionally glitches"),
    PUFFERFISH("pufferfish", "Pufferfish", "Do not startle"),
    WISP("wisp", "Wisp", "Cool blue flame"),
    ;

    companion object {
        /** Shown for a peer on an older build, or one sending an id this build doesn't know. */
        val FALLBACK = GHOST

        /** Null for a null/unknown id — never throws, since the value may come from a peer. */
        fun fromId(id: String?): Avatar? = entries.firstOrNull { it.id == id }
    }
}
