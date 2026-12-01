package com.mateus.glasswallsync.data

data class BinauralShaderOption(
    val id: String,
    val name: String
)

object BinauralShadersCatalog {
    val all: List<BinauralShaderOption> = listOf(
        BinauralShaderOption("galaxybits", "Todos os 37 Shaders"),
        BinauralShaderOption("softaurora", "Soft Aurora"),
        BinauralShaderOption("particles", "Particles OGL 3D"),
        BinauralShaderOption("ghostfibers", "Ghost Fibers"),
        BinauralShaderOption("plasmawave", "Plasma Wave"),
        BinauralShaderOption("strands", "Strands Ethereal"),
        BinauralShaderOption("siderays", "Side Rays"),
        BinauralShaderOption("beams", "Beams 3D"),
        BinauralShaderOption("floatinglines", "Floating Lines"),
        BinauralShaderOption("silk", "Silk Cloth"),
        BinauralShaderOption("radar", "Tactical Radar"),
        BinauralShaderOption("ripplegrid", "Ripple Grid"),
        BinauralShaderOption("pixelblast", "Pixel Blast"),
        BinauralShaderOption("magicrings", "Magic Rings"),
        BinauralShaderOption("gridscan", "Grid Scan"),
        BinauralShaderOption("liquidchrome", "Liquid Chrome"),
        BinauralShaderOption("linewaves", "Line Waves"),
        BinauralShaderOption("ferrofluid", "Ferrofluid"),
        BinauralShaderOption("dither", "Dither Wave"),
        BinauralShaderOption("darkveil", "Dark Veil"),
        BinauralShaderOption("webthreads", "Web Threads"),
        BinauralShaderOption("topography", "Topography"),
        BinauralShaderOption("balatro", "Balatro Vortex"),
        BinauralShaderOption("faultyterminal", "Faulty Terminal"),
        BinauralShaderOption("morphslider", "Morph Slider"),
        BinauralShaderOption("antigravity", "Antigravity"),
        BinauralShaderOption("aurora", "Aurora Borealis"),
        BinauralShaderOption("letterglitch", "Letter Glitch"),
        BinauralShaderOption("plasma", "Sine Plasma"),
        BinauralShaderOption("liquidether", "Liquid Ether"),
        BinauralShaderOption("orb", "Energy Orb"),
        BinauralShaderOption("prism", "Prism Refraction"),
        BinauralShaderOption("prismaticburst", "Prismatic Burst"),
        BinauralShaderOption("lightning", "Lightning Arc"),
        BinauralShaderOption("evileye", "Evil Eye"),
        BinauralShaderOption("lighttunnel", "Light Tunnel"),
        BinauralShaderOption("ancidsquares", "Acid Squares"),
        BinauralShaderOption("moltenmetal", "Molten Metal"),
        BinauralShaderOption("none", "Desligado (#000000)")
    )
}
