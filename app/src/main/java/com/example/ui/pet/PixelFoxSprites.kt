package com.example.ui.pet

import androidx.compose.ui.graphics.Color

enum class FoxState {
    IDLE,       // Sitting relaxed
    WALKING,    // Strolling with 4-frame trot animation
    TRANSITION, // Smooth settle transition into target pose
    SLEEPING    // Sleeping peacefully or holding equipped pose
}

internal data class PixelItem(
    val c: Int,
    val r: Int,
    val color: Color
)

internal data class ActiveClickPop(
    val id: Long,
    val startTime: Long,
    val offsetX: Float
)

internal data class SnowSplashParticle(
    val id: Long,
    val vx: Float,
    val vy: Float,
    val startOffsetX: Float,
    val startOffsetY: Float,
    val sizePixels: Float,
    val startTimeMs: Long
)

// 1. SLEEPING (Default: 0/1 floating Z only, body remains still)
internal val EXACT_FOX_SLEEP_0 = listOf(
    "..ZZZ...........", // 0 Z top
    "...Z............", // 1 Z diagonal
    "..ZZZ...........", // 2 Z bottom
    "....PP.....PP...", // 3 Ears top
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Sleep eye slits
    "...PPWWBBWWPP...", // 8 Snout + black nose
    "....WWWWWWWW....", // 9 White snout
    ".WWW.PPPPPP.....", // 10 Curled tail white tip + body
    ".WPP.PWWWWP.....", // 11 Tail + white belly
    ".WPP.PWWWWP.....", // 12 Tail + white belly
    "..PP.PWWWWP.....", // 13 Tail base + white belly
    ".....PPPPPP.....", // 14 Bottom base
    "................"  // 15
)

internal val EXACT_FOX_SLEEP_1 = listOf(
    "...ZZZ..........", // 0 Z floated up & right
    "....Z...........", // 1
    "...ZZZ..........", // 2
    "....PP.....PP...", // 3 Ears top (exact same body)
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Sleep eye slits
    "...PPWWBBWWPP...", // 8 Snout + black nose
    "....WWWWWWWW....", // 9 White snout
    ".WWW.PPPPPP.....", // 10 Body remains completely still
    ".WPP.PWWWWP.....", // 11
    ".WPP.PWWWWP.....", // 12
    "..PP.PWWWWP.....", // 13
    ".....PPPPPP.....", // 14 Bottom base
    "................"  // 15
)

// 2. IDLE / HEART TAP
internal val EXACT_FOX_IDLE = listOf(
    "................", // 0
    "................", // 1
    "................", // 2
    "....PP.....PP...", // 3 Ears top
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBPPPPPPBP...", // 7 Open eyes (B)
    "...PPWWBBWWPP...", // 8 Snout + black nose
    "....WWWWWWWW....", // 9 White snout
    ".....PPPPPP.WWW.", // 10 Chest + tail white tip on right
    ".....PWWWWP.PPW.", // 11 White belly + orange tail
    ".....PWWWWP.PPW.", // 12 White belly + orange tail
    ".....PWWWWP.PP..", // 13 White belly + tail base
    ".....PPPPPP.....", // 14 Bottom base
    "................"  // 15
)

// 2.5 PICNIC ONIGIRI POSE (野餐飯糰: 0/1)
internal val EXACT_FOX_PICNIC_0 = listOf(
    "......HH........", // 0 Happy heart
    ".....HHHH.......", // 1
    "......HH........", // 2
    "....PP.....PP...", // 3 Ears top
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Happy blissful eyes
    "...PPWWBBWWPP...", // 8 Snout + nose
    "....WWWWWWWW....", // 9 White cheeks
    "....PP.OO.PP....", // 10 Paws holding rice ball (OO = rice)
    "....P.OOOO.P.WWW", // 11 Rice ball middle + tail tip
    "..PP.OOBBOO.PPW.", // 12 Seaweed wrap (BB)
    ".RORORWWWWOROROR", // 13 Red & cream checkered picnic mat
    "RORORORORORORORO", // 14
    "................"  // 15
)

internal val EXACT_FOX_PICNIC_1 = listOf(
    ".......HH.......", // 0
    "......HHHH......", // 1
    ".......HH.......", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW....", // 9
    "....PP.OO.PP....", // 10 Clean white onigiri top!
    "....P.OOOO.P..WW", // 11 Tail wag!
    "..PP.OOBBOO.PPWW", // 12
    ".RORORWWWWOROROR", // 13
    "RORORORORORORORO", // 14
    "................"  // 15
)

// 2.6 KOTATSU WINTER POSE (暖呼呼被爐: 0/1)
internal val EXACT_FOX_KOTATSU_0 = listOf(
    "..ZZZ...........", // 0 Cozy Z
    "...Z............", // 1
    "..ZZZ...........", // 2
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7 Snuggly closed eyes
    "...PPWWBBWWPPE..", // 8 Leaf squarely above mandarin on tabletop
    "....WWWWWWWWLL..", // 9 Golden mandarin orange resting on table
    "..MMMMMMMMMMMM..", // 10 Warm wooden kotatsu tabletop
    ".RRRRRRRRRRRRRR.", // 11 Crimson kotatsu quilt
    ".RROORROORROORR.", // 12 Neat checkered quilt pattern
    ".RRRRRRRRRRRRRR.", // 13 Clean quilt edge (no stray white pixel)
    ".MOOOOOOOOOOOOM.", // 14 Wood legs & cream quilt trim grounded on floor
    "................"  // 15
)

internal val EXACT_FOX_KOTATSU_1 = listOf(
    "...ZZZ..........", // 0 Z drifted
    "....Z...........", // 1
    "...ZZZ..........", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPPE..", // 8
    "....WWWWWWWWLl..", // 9 Mandarin glint
    "..MMMMMMMMMMMM..", // 10
    ".RRRRRRRRRRRRRR.", // 11
    ".OORROORROORROO.", // 12 Warm quilt shimmer
    ".RRRRRRRRRRRRRR.", // 13
    ".MOOOOOOOOOOOOM.", // 14
    "................"  // 15
)

// 2.7 STARGAZE TELESCOPE POSE (星空望遠鏡: 0/1)
internal val EXACT_FOX_STARGAZE_0 = listOf(
    "...........Y....", // 0 Twinkling gold star
    "..........YYY.l.", // 1
    "...........Y....", // 2
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4
    "...PPP....PPP.TT", // 5 Telescope front lens pointing skyward
    "...PPPPPPPPPPuu.", // 6 Deep navy telescope barrel
    "...PBPPPPPPBPLu.", // 7 Bright eyes + brass eyepiece collar
    "...PPWWBBWWPP.M.", // 8 Equatorial mount head directly beneath barrel
    "....WWWWWWWW.MMM", // 9 Wooden tripod hub
    ".WWW.PPPPPP..M.M", // 10 Tail + body + tripod legs
    ".WPP.PWWWWP..M.M", // 11
    ".WPP.PWWWWP.M..M", // 12
    "..PP.PWWWWP.M..M", // 13
    ".....PPPPPP.M..M", // 14 Fox base & tripod feet both planted cleanly on floor
    "................"  // 15
)

internal val EXACT_FOX_STARGAZE_1 = listOf(
    "...........l..Y.", // 0 Star shimmer
    "..........lYl...", // 1
    "...........l....", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP.AA", // 5 Lens starlight glint!
    "...PPPPPPPPPPuu.", // 6
    "...PBPPPPPPBPLu.", // 7
    "...PPWWBBWWPP.M.", // 8
    "....WWWWWWWW.MMM", // 9
    ".WWW.PPPPPP..M.M", // 10
    ".WPP.PWWWWP..M.M", // 11
    ".WPP.PWWWWP.M..M", // 12
    "..PP.PWWWWP.M..M", // 13
    ".....PPPPPP.M..M", // 14
    "................"  // 15
)

// 2.8 ACOUSTIC GUITAR POSE (民謠吉他手: 0/1)
internal val EXACT_FOX_GUITAR_0 = listOf(
    "........U.......", // 0 Musical note
    "........UU......", // 1
    ".......UU.......", // 2
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7 Groove closed eyes
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW.LL.", // 9 Gold tuning pegs at headstock
    ".WWW.PPPPPP.MM..", // 10 Guitar neck + tail
    ".WPP.PPPP.MMMM..", // 11 Neck joining upper guitar body
    "..PP.PPPMMMOOMM.", // 12 Paw strumming + mahogany body with cream rosette
    "....MMMMMBOOOMM.", // 13 Dark soundhole (B) in cream ring (O)
    "....PPPP.MMMMMM.", // 14 Seated fox + acoustic lower bout grounded cleanly
    "................"  // 15
)

internal val EXACT_FOX_GUITAR_1 = listOf(
    "..........Y.....", // 0 Note bounced!
    "..........YYU...", // 1
    ".........YY.....", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW.Ll.", // 9 Tuning pegs glint
    ".WWW.PPPPPP.MM..", // 10
    ".WPP.PPPP.MMMM..", // 11
    "..PP.PPWMMMllMM.", // 12 Paw strums & gold strings shimmer!
    "....MMMMMBOOOMM.", // 13
    "....PPPP.MMMMMM.", // 14
    "................"  // 15
)

// 2.9 ONSEN HOT SPRING POSE (溫泉泡湯: 0/1)
internal val EXACT_FOX_ONSEN_0 = listOf(
    "....S......S....", // 0 Rising steam wisps
    ".....S....S.....", // 1
    "......WWWW......", // 2 Folded white onsen towel on head!
    "....PPWWWWPP....", // 3 Ears flanking towel
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7 Relaxed blissful eyes
    "..CPPWWBBWWPPC..", // 8 Rosy warm cheeks
    "....WWWWWWWW....", // 9
    "..TTTTTTTTTTTT..", // 10 Warm teal spring water
    ".MAAAAAAAAAAAAM.", // 11 Hinoki wood rim + water shimmer
    ".MTTTTTTTTTTTTM.", // 12 Hinoki wooden tub
    ".MMTTTTTTTTTTMM.", // 13
    "..MMMMMMMMMMMM..", // 14 Tub base
    "................"  // 15
)

internal val EXACT_FOX_ONSEN_1 = listOf(
    ".....S....S.....", // 0 Steam drifted up!
    "......S..S......", // 1
    "......WWWW......", // 2
    "....PPWWWWPP....", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "..CPPWWBBWWPPC..", // 8
    "....WWWWWWWW....", // 9
    "..AAATTTAAATTA..", // 10 Rippling hot spring surface!
    ".MTTTTTTTTTTTTM.", // 11
    ".MAAAATTTTAAAAM.", // 12
    ".MMTTTTTTTTTTMM.", // 13
    "..MMMMMMMMMMMM..", // 14
    "................"  // 15
)

// 2.10 RGB GAMING DESK POSE (電競宅狐: 0/1)
internal val EXACT_FOX_GAMING_0 = listOf(
    "................", // 0
    "................", // 1
    "................", // 2
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PABPPPPBAP...", // 7 Cyan monitor glow reflecting in focused eyes
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW....", // 9
    "....PuuuuuuP....", // 10 Paws reaching behind sleek dark monitor bezel
    "...PPuTTTTuPP...", // 11 Glowing cyan monitor back + arms
    "...WWuTAATuWW...", // 12 Paws on keyboard + solid monitor screen
    ".MMMMUUUUUUMMMM.", // 13 RGB desk surface
    "..MM.PWWWWP.MM..", // 14 Desk legs & seated fox body (clean edges)
    "................"  // 15
)

internal val EXACT_FOX_GAMING_1 = listOf(
    "................", // 0
    "................", // 1
    "................", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PABPPPPBAP...", // 7
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW....", // 9
    "....WuuuuuuW....", // 10 Paws tap slightly!
    "...PPuAAAAuPP...", // 11 Bright cyan screen pulse!
    "...WWuTTTTuWW...", // 12
    ".MMMMEEEEEEMMMM.", // 13 RGB color shift on desk strip
    "..MM.PWWWWP.MM..", // 14
    "................"  // 15
)

// 3. WAVING PAW POSE (熱情招手: 0/1)
internal val EXACT_FOX_WAVE_0 = listOf(
    "................", // 0
    "..............Y.", // 1 Sparkle
    ".............YYY", // 2
    "....PP.....PP.Y.", // 3 Right ear cleanly separated from raised paw
    "...PCP....PCP...", // 4
    "...PPP....PPP.WW", // 5 Fluffy white-tipped waving paw raised cleanly!
    "...PPPPPPPPPP.PP", // 6 Arm outside head
    "...PBPPPPPPBP.PP", // 7 Bright open eyes
    "...PPWWBBWWPPPP.", // 8 Arm connects cleanly down to shoulder
    "....WWWWWWWWPP..", // 9
    ".....PPPPPP.WWW.", // 10 Body + tail
    ".....PWWWWP.PPW.", // 11 White belly
    ".....PWWWWP.PPW.", // 12
    ".....PWWWWP.PP..", // 13
    ".....PPPPPP.....", // 14
    "................"  // 15
)

internal val EXACT_FOX_WAVE_1 = listOf(
    ".............Y..", // 0 Sparkle shifted
    "............YYY.", // 1
    ".............Y..", // 2
    "....PP.....PP...", // 3
    "...PCP....PCPWW.", // 4 Waving paw tilted gently inward!
    "...PPP....PPPWW.", // 5
    "...PPPPPPPPPPPP.", // 6
    "...PBPPPPPPBPPP.", // 7 Open eyes
    "...PPWWBBWWPPPP.", // 8 Shoulder connection
    "....WWWWWWWWPP..", // 9
    ".....PPPPPP.WWW.", // 10
    ".....PWWWWP.PPW.", // 11
    ".....PWWWWP.PPW.", // 12
    ".....PWWWWP.PP..", // 13
    ".....PPPPPP.....", // 14
    "................"  // 15
)

// 4. LOAF POSE (貓貓母雞蹲: 0/1)
internal val EXACT_FOX_LOAF_0 = listOf(
    "................", // 0
    "................", // 1
    "................", // 2
    "....PP.....PP...", // 3 Ears top
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Cozy closed eyes
    "...PPWWBBWWPP...", // 8 Snout + black nose
    "....WWWWWWWW....", // 9 White cheeks
    "...PPPPPPPPPP...", // 10 Round shoulders
    "..PPPPWWWWPPPP..", // 11 Tucked chest & body
    ".WWPPPWWWWPPPW..", // 12 Fluffy tail curled around front
    ".WWPPPPPPPPPPW..", // 13 Base of loaf + tail
    "..PPPPPPPPPP....", // 14 Resting squarely on floor
    "................"  // 15
)

internal val EXACT_FOX_LOAF_1 = listOf(
    "................", // 0
    "................", // 1
    "................", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW....", // 9
    "...PPPPPPPPPP.W.", // 10 Fluffy tail tip flicks upward!
    "..PPPPWWWWPPPW..", // 11
    ".WWPPPWWWWPPPP..", // 12
    ".WWPPPPPPPPPP...", // 13
    "..PPPPPPPPPP....", // 14
    "................"  // 15
)

// 5. DEEP SLEEP WITH BLANKET (熟睡毛毯: 0/1)
internal val EXACT_FOX_DEEPSLEEP_0 = listOf(
    "..ZZZ...........", // 0 Z top
    "...Z............", // 1 Z diagonal
    "..ZZZ...........", // 2 Z bottom
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Sleep eyes
    "...PPWWBBWWPP...", // 8 Snout + nose
    "....WWWWWWWW....", // 9 White snout
    "...WWWWWWWWWW...", // 10 Crisp folded duvet hem!
    "..DD.PP..PP.DD..", // 11 Little paws holding blanket!
    ".DDDDDDDDDDDDDD.", // 12 Cozy quilt blanket
    ".DDAADDDDDDAADD.", // 13 A = soft light accent on quilt
    ".WWWDDDDDDDDDD..", // 14 Bushy white tail tip peeking out
    "................"  // 15
)

internal val EXACT_FOX_DEEPSLEEP_1 = listOf(
    "....ZZZ.........", // 0 Z floated up & right
    ".....Z..........", // 1
    "....ZZZ.........", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPP...", // 8
    "...WWWWWWWWWW...", // 9 Duvet hem breathes upward
    "..DD.PP..PP.DD..", // 10 Paws holding blanket
    ".DDDDDDDDDDDDDD.", // 11
    ".DDAADDDDDDAADD.", // 12
    ".DDDDDDDDDDDDDD.", // 13
    ".WWWDDDDDDDDDD..", // 14
    "................"  // 15
)

// 6. STRETCH POSE (元氣伸懶腰: 0/1)
internal val EXACT_FOX_STRETCH_0 = listOf(
    "................", // 0
    ".............WWW", // 1 Fluffy tail arched gracefully behind right back!
    "............WWPP", // 2
    "....PP.....PP.PP", // 3 Standard ears stay completely separate from tail
    "...PCP....PCP.PP", // 4 Pink inner ears + tail curve
    "...PPP....PPP.PP", // 5 Ear base + tail
    "...PPPPPPPPPP.PP", // 6 Forehead + tail
    "...PBBPPPPBBP.PP", // 7 Happy satisfied stretch eyes
    "...PPWWBBWWPPPP.", // 8 Snout + tail connecting to raised hip
    "....WWWWWWWWPP..", // 9 White cheeks + hip
    "....PPPPPPPP....", // 10 Low dipped stretching torso
    "...PPPWWWWPPP...", // 11 Front shoulders reaching forward
    "..PPP.WWWW.PPP..", // 12 Forelegs stretching
    ".WWPP.PPPP.PPWW.", // 13 Solid lower chest + paws extending
    ".WWWW......WWWW.", // 14 Flat white paws planted cleanly on ground!
    "................"  // 15
)

internal val EXACT_FOX_STRETCH_1 = listOf(
    "................", // 0
    "............WWW.", // 1 Tail tip sways playfully!
    "............WWPP", // 2
    "....PP.....PP.PP", // 3
    "...PCP....PCP.PP", // 4
    "...PPP....PPP.PP", // 5
    "...PPPPPPPPPP.PP", // 6
    "...PBBPPPPBBP.PP", // 7
    "...PPWWBBWWPPPP.", // 8
    "....WWWWWWWWPP..", // 9
    "....PPPPPPPP....", // 10
    "...PPPWWWWPPP...", // 11
    "..PPP.WWWW.PPP..", // 12
    ".WWPP.PPPP.PPWW.", // 13
    "WWWWW......WWWWW", // 14 Paws stretch slightly wider into floor!
    "................"  // 15
)

// 7. PINK PILLOW POSE (粉紅軟枕: 0/1)
internal val EXACT_FOX_PILLOW_0 = listOf(
    "..ZZZ...........", // 0
    "...Z............", // 1
    "..ZZZ...........", // 2
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Sleep eyes
    "...PPWWBBWWPP...", // 8 Snout
    ".WKKKKWWWWKKKKW.", // 9 Plush pink pillow (K) with white piping (W)
    "WKKKKKPPPPKKKKKW", // 10 Soft fluffy pillow cushion
    "WKKkKKPWWPKKKkKW", // 11 k = pillow tuft highlight
    ".WKKKKPWWPKKKKW.", // 12 Pillow base & white chest
    ".WWW..PPPP..WWW.", // 13 Pillow tassel corners
    ".....PPPPPP.....", // 14 Ground base
    "................"  // 15
)

internal val EXACT_FOX_PILLOW_1 = listOf(
    "....ZZZ.........", // 0 Z floated up
    ".....Z..........", // 1
    "....ZZZ.........", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPP...", // 8
    "WWKKKKWWWWKKKKWW", // 9 Pillow compressed squishy!
    "WKKKKKPPPPKKKKKW", // 10
    "WKKkKKPWWPKKKkKW", // 11
    ".WKKKKPWWPKKKKW.", // 12
    ".WWW..PPPP..WWW.", // 13
    ".....PPPPPP.....", // 14
    "................"  // 15
)

// 8. BELLY RUB POSE (翻肚討摸: 0/1)
internal val EXACT_FOX_BELLY_RUB_0 = listOf(
    "......HH........", // 0 H = sweet pink love heart
    ".....HHHH.......", // 1
    "......HH........", // 2
    "................", // 3 Clean space above cozy curled hind paws
    "....WW....WW....", // 4 Rounded hind toe tips up
    "....PP.WW.PP....", // 5 Hind legs connected smoothly to torso
    "...PPWWWWWWPP...", // 6 Big soft round white tummy!
    "..WWPWWWWWWPWW..", // 7 Soft front paws curled beside tummy
    "..PP.PPPPPP.PP..", // 8 Shoulders connected naturally
    ".....PPPPPP.....", // 9 Neck aligned at row 9 for belly-rub accessories
    "....PPPPPPPP....", // 10 Upside down head
    "...PBBPPPPBBP...", // 11 Happy smiling closed eyes (aligned row 11)
    "...PPWWBBWWPP...", // 12 Little nose
    "...PPP....PPP...", // 13
    "...PCP....PCP...", // 14 Ears touching ground!
    "....PP.....PP..."  // 15
)

internal val EXACT_FOX_BELLY_RUB_1 = listOf(
    ".......HH.......", // 0 Heart shifts right
    "......HHHH......", // 1
    ".......HH.......", // 2
    "....WW....WW....", // 3 Hind paws kick playfully up 1px!
    "....PP....PP....", // 4
    "....PP.WW.PP....", // 5
    "...PPWWWWWWPP...", // 6
    "...WPWWWWWWPW...", // 7 Front paws wave inward gently!
    "...P.PPPPPP.P...", // 8
    ".....PPPPPP.....", // 9
    "....PPPPPPPP....", // 10
    "...PBBPPPPBBP...", // 11
    "...PPWWBBWWPP...", // 12
    "...PPP....PPP...", // 13
    "...PCP....PCP...", // 14
    "....PP.....PP..."  // 15
)

// 9. TEA TIME POSE (悠閒下午茶: 0/1)
internal val EXACT_FOX_TEA_TIME_0 = listOf(
    ".......S........", // 0 S = wispy steam
    "........S.......", // 1
    ".......S........", // 2
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Contented sipping closed eyes
    "...PPWWBBWWPP...", // 8 Snout + nose
    "....WWWWWWWW....", // 9 White cheeks
    ".....POTTOP.....", // 10 Paws gripping warm teacup rim
    "....PPOOOOPPWWW.", // 11 Paws holding ceramic mug + tail tip
    ".....PMMMMP.PPW.", // 12 Wooden coaster/saucer under mug
    ".....PWWWWP.PPW.", // 13 Belly + tail
    ".....PPPPPP.PP..", // 14 Base
    "................"  // 15
)

internal val EXACT_FOX_TEA_TIME_1 = listOf(
    "........S.......", // 0 Steam moves right
    ".......S........", // 1
    "........S.......", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW....", // 9
    ".....POEEOP.....", // 10 Matcha/warm tea shimmer!
    "....PPOOOOPPWWW.", // 11
    ".....PMMMMP.PPW.", // 12
    ".....PWWWWP.PPW.", // 13
    ".....PPPPPP.PP..", // 14
    "................"  // 15
)

// 10. MEDITATE POSE (禪意冥想: 0/1)
internal val EXACT_FOX_MEDITATE_0 = listOf(
    ".......Y........", // 0 Y = golden focus orb
    "......YYY.......", // 1
    ".......Y........", // 2
    "....PP.....PP...", // 3 Ears
    "...PCP....PCP...", // 4 Pink inner ear
    "...PPP....PPP...", // 5 Ear base
    "...PPPPPPPPPP...", // 6 Forehead
    "...PBBPPPPBBP...", // 7 Serene closed eyes
    "...PPWWBBWWPP...", // 8 Snout + black nose
    "....WWWWWWWW....", // 9 White cheeks
    "....PPPPPPPP....", // 10 Shoulders
    "...PP.WWWW.PP...", // 11 Symmetrical paws in meditation mudra!
    "..PPP.WWWW.PPP..", // 12 Lotus knees
    "..PPP.PPPP.PPP..", // 13 Crossed legs
    "..LLllLLLLllLL..", // 14 Golden lotus throne (L = gold, l = light gold)
    "................"  // 15
)

internal val EXACT_FOX_MEDITATE_1 = listOf(
    "......YYY.......", // 0 Golden aura pulses outward
    ".....YYYYY......", // 1
    "......YYY.......", // 2
    "....PP.....PP...", // 3
    "...PCP....PCP...", // 4
    "...PPP....PPP...", // 5
    "...PPPPPPPPPP...", // 6
    "...PBBPPPPBBP...", // 7
    "...PPWWBBWWPP...", // 8
    "....WWWWWWWW....", // 9
    "....PPPPPPPP....", // 10
    "...PP.WWWW.PP...", // 11
    "..PPP.WWWW.PPP..", // 12
    "..PPP.PPPP.PPP..", // 13
    ".lLLllLLLLllLLl.", // 14 Lotus throne radiates outer light!
    "................"  // 15
)

// 11. BOOK STUDY POSE (學霸讀書: 0/1)
internal val EXACT_FOX_BOOK_STUDY_0 = listOf(
    "................", // 0
    "....PP.....PP...", // 1 Ears
    "...PCP....PCP...", // 2 Inner ear
    "...PPP....PPP...", // 3
    "...PPPPPPPPPP...", // 4 Forehead
    "...GGGPPPPGGG...", // 5 Symmetrical golden glasses top rims (G)
    "...GBGPGGPGBG...", // 6 Symmetrical golden glasses + bridge + eyes (B)
    "...PPWWBBWWPP...", // 7 Snout + nose
    "....WWWWWWWW....", // 8 Cheeks looking down at book
    "....PP....PP....", // 9 Paws turning open book on desk
    "..MMTTWWWWTTMM..", // 10 Open magical book (M = leather cover, T = runes, W = pages)
    ".MMMMMMMMMMMMMM.", // 11 Wooden study desk top
    "..MM.PWWWWP.MM..", // 12 Fox body tucked cleanly behind study desk
    "..MM.PWWWWP.MM..", // 13 Desk legs + body
    "..MM.PPPPPP.MM..", // 14 Grounded cleanly on row 14
    "................"  // 15
)

internal val EXACT_FOX_BOOK_STUDY_1 = listOf(
    "................", // 0
    "....PP.....PP...", // 1
    "...PCP....PCP...", // 2
    "...PPP....PPP...", // 3
    "...PPPPPPPPPP...", // 4
    "...GGGPPPPGGG...", // 5
    "...GBGPGGPGBG...", // 6
    "...PPWWBBWWPP...", // 7
    "....WWWWWWWW....", // 8
    "....PP.WW.PP....", // 9 Paws turning page!
    "..MMGGWWWWGGMM..", // 10 Magic runes glowing gold!
    ".MMMMMMMMMMMMMM.", // 11
    "..MM.PWWWWP.MM..", // 12
    "..MM.PWWWWP.MM..", // 13
    "..MM.PPPPPP.MM..", // 14
    "................"  // 15
)

// 12. DIVE SNOW POSE (跳雪倒栽蔥: 0/1)
internal val EXACT_FOX_DIVE_SNOW_0 = listOf(
    ".......WWW......", // 0 Fluffy white tail tip pointing to the sky!
    "......WWPPW.....", // 1
    "......WPPPPW....", // 2
    ".......PPPP.....", // 3 Orange bushy tail
    ".......PPPP.....", // 4 Tail base
    ".....PP.PP.PP...", // 5 Hind legs and paws sticking up!
    ".....PP....PP...", // 6
    ".....PPPPPPPP...", // 7 Plump fox rear end
    "......PPPPPP....", // 8 Body diving downward
    ".......PPPP.....", // 9 Torso entering snow
    "...SSSSSSSSSS...", // 10 S = fluffy puffy white snow bank!
    "..SSSSSSSSSSSS..", // 11
    ".SSSS.WWWW.SSSS.", // 12 Snow powder exploding
    "SSSSSSSSSSSSSSSS", // 13 Deep snowy ground
    "SSSSSSSSSSSSSSSS", // 14
    "................"  // 15
)

internal val EXACT_FOX_DIVE_SNOW_1 = listOf(
    "........WWW.....", // 0 Tail wagged right!
    ".......WWPPW....", // 1
    ".......WPPPPW...", // 2
    "........PPPP....", // 3
    ".......PPPP.....", // 4
    ".....PP.PP.PP...", // 5 Hind paws kick slightly
    ".....PP....PP...", // 6
    ".....PPPPPPPP...", // 7
    "......PPPPPP....", // 8
    ".......PPPP.....", // 9
    "..SSSSSSSSSSSS..", // 10 Snow puffs dynamic
    ".SSSSSSSSSSSSSS.", // 11
    "SSSS..WWWW..SSSS", // 12
    "SSSSSSSSSSSSSSSS", // 13
    "SSSSSSSSSSSSSSSS", // 14
    "................"  // 15
)

// 13. WALK FRAMES
internal val EXACT_FOX_WALK_0 = listOf(
    "................",
    "................",
    "................",
    "....PP.....PP...",
    "...PCP....PCP...",
    "...PPP....PPP...",
    "...PPPPPPPPPP...",
    "...PBPPPPPPBP...",
    "...PPWWBBWWPP...",
    "....WWWWWWWW....",
    ".....PPPPPP.WWW.",
    ".....PWWWWP.PPW.",
    ".....PWWWWP.PPW.",
    "....PPWWWWP.PP..",
    "...PP...PP......",
    "................"
)

internal val EXACT_FOX_WALK_1 = listOf(
    "................",
    "................",
    "................",
    "................",
    "....PP.....PP...",
    "...PCP....PCP...",
    "...PPP....PPP...",
    "...PPPPPPPPPP...",
    "...PBPPPPPPBP...",
    "...PPWWBBWWPP...",
    "....WWWWWWWW....",
    ".....PPPPPP.WWW.",
    ".....PWWWWP.PPW.",
    ".....PWWWWP.PP..",
    ".....PPPPPP.....",
    "................"
)

internal val EXACT_FOX_WALK_2 = listOf(
    "................",
    "................",
    "................",
    "....PP.....PP...",
    "...PCP....PCP...",
    "...PPP....PPP...",
    "...PPPPPPPPPP...",
    "...PBPPPPPPBP...",
    "...PPWWBBWWPP...",
    "....WWWWWWWW....",
    ".....PPPPPP.WWW.",
    ".....PWWWWP.PPW.",
    ".....PWWWWP.PPW.",
    ".....PWWWWPP.PP.",
    "......PP...PP...",
    "................"
)

internal val EXACT_FOX_WALK_3 = EXACT_FOX_WALK_1

internal const val VALID_FOX_SPRITE_CHARS = ".PCWBZYKkDALlMTSGHRrEeUuO"

internal fun allFoxSpriteGridsForValidation(): Map<String, List<String>> = mapOf(
    "sleep_0" to EXACT_FOX_SLEEP_0,
    "sleep_1" to EXACT_FOX_SLEEP_1,
    "idle" to EXACT_FOX_IDLE,
    "picnic_0" to EXACT_FOX_PICNIC_0,
    "picnic_1" to EXACT_FOX_PICNIC_1,
    "kotatsu_0" to EXACT_FOX_KOTATSU_0,
    "kotatsu_1" to EXACT_FOX_KOTATSU_1,
    "stargaze_0" to EXACT_FOX_STARGAZE_0,
    "stargaze_1" to EXACT_FOX_STARGAZE_1,
    "guitar_0" to EXACT_FOX_GUITAR_0,
    "guitar_1" to EXACT_FOX_GUITAR_1,
    "onsen_0" to EXACT_FOX_ONSEN_0,
    "onsen_1" to EXACT_FOX_ONSEN_1,
    "gaming_0" to EXACT_FOX_GAMING_0,
    "gaming_1" to EXACT_FOX_GAMING_1,
    "wave_0" to EXACT_FOX_WAVE_0,
    "wave_1" to EXACT_FOX_WAVE_1,
    "loaf_0" to EXACT_FOX_LOAF_0,
    "loaf_1" to EXACT_FOX_LOAF_1,
    "deepsleep_0" to EXACT_FOX_DEEPSLEEP_0,
    "deepsleep_1" to EXACT_FOX_DEEPSLEEP_1,
    "stretch_0" to EXACT_FOX_STRETCH_0,
    "stretch_1" to EXACT_FOX_STRETCH_1,
    "pillow_0" to EXACT_FOX_PILLOW_0,
    "pillow_1" to EXACT_FOX_PILLOW_1,
    "belly_rub_0" to EXACT_FOX_BELLY_RUB_0,
    "belly_rub_1" to EXACT_FOX_BELLY_RUB_1,
    "tea_time_0" to EXACT_FOX_TEA_TIME_0,
    "tea_time_1" to EXACT_FOX_TEA_TIME_1,
    "meditate_0" to EXACT_FOX_MEDITATE_0,
    "meditate_1" to EXACT_FOX_MEDITATE_1,
    "book_study_0" to EXACT_FOX_BOOK_STUDY_0,
    "book_study_1" to EXACT_FOX_BOOK_STUDY_1,
    "dive_snow_0" to EXACT_FOX_DIVE_SNOW_0,
    "dive_snow_1" to EXACT_FOX_DIVE_SNOW_1,
    "walk_0" to EXACT_FOX_WALK_0,
    "walk_1" to EXACT_FOX_WALK_1,
    "walk_2" to EXACT_FOX_WALK_2,
    "walk_3" to EXACT_FOX_WALK_3
)

internal val COLOR_PINK = Color(0xFFFFB5B5)
internal val COLOR_EYE_NOSE = Color(0xFF0F172A)
internal val COLOR_SLEEP_Z = Color(0xFF5AA3FF)
internal val COLOR_SPARK = Color(0xFFFBBF24)
internal val COLOR_PILLOW_PINK = Color(0xFFF472B6)
internal val COLOR_PILLOW_TUFT = Color(0xFFFDF2F8)
internal val COLOR_DUVET_BLUE = Color(0xFF38BDF8)
internal val COLOR_DUVET_ACCENT = Color(0xFFBAE6FD)
internal val COLOR_LOTUS_GOLD = Color(0xFFF59E0B)
internal val COLOR_LOTUS_LIGHT = Color(0xFFFEF08A)
internal val COLOR_WOOD_BROWN = Color(0xFF78350F)
internal val COLOR_TEAL_BLUE = Color(0xFF0284C7)
internal val COLOR_SNOW_PUFF = Color(0xFFE0F2FE)
internal val COLOR_GLASSES_GOLD = Color(0xFFFBBF24)
internal val COLOR_HEART_PINK = Color(0xFFF43F5E)
internal val COLOR_CRIMSON_BRIGHT = Color(0xFFEF4444)
internal val COLOR_CRIMSON_DARK = Color(0xFF991B1B)
internal val COLOR_EMERALD_BRIGHT = Color(0xFF10B981)
internal val COLOR_EMERALD_DARK = Color(0xFF065F46)
internal val COLOR_INDIGO_BRIGHT = Color(0xFF6366F1)
internal val COLOR_NAVY_DARK = Color(0xFF1E1B4B)
internal val COLOR_WARM_CREAM = Color(0xFFFEF3C7)

private val COLOR_DEFAULT_PRIMARY = Color(0xFFFF7700)
private val COLOR_DEFAULT_CHEST = Color(0xFFFFFFFF)
private val COLOR_SNOW_PRIMARY = Color(0xFFE2E8F0)
private val COLOR_SNOW_CHEST = Color(0xFFFFFFFF)
private val COLOR_OBSIDIAN_PRIMARY = Color(0xFF334155)
private val COLOR_OBSIDIAN_CHEST = Color(0xFF64748B)
private val COLOR_GOLD_PRIMARY = Color(0xFFF59E0B)
private val COLOR_GOLD_CHEST = Color(0xFFFEF3C7)
private val COLOR_PINK_PRIMARY = Color(0xFFF472B6)
private val COLOR_PINK_CHEST = Color(0xFFFFF1F2)
private val COLOR_LAVENDER_PRIMARY = Color(0xFF8B5CF6)
private val COLOR_LAVENDER_CHEST = Color(0xFFEDE9FE)
private val COLOR_MINT_PRIMARY = Color(0xFF10B981)
private val COLOR_MINT_CHEST = Color(0xFFD1FAE5)
private val COLOR_CRIMSON_PRIMARY = Color(0xFFDC2626)
private val COLOR_CRIMSON_CHEST = Color(0xFFFFEDD5)
private val COLOR_SHADOW_PRIMARY = Color(0xFF312E81)
private val COLOR_SHADOW_CHEST = Color(0xFFA5F3FC)
private val COLOR_MATCHA_PRIMARY = Color(0xFF65A30D)
private val COLOR_MATCHA_CHEST = Color(0xFFECFCCB)
private val COLOR_ROSE_GOLD_PRIMARY = Color(0xFFE1708F)
private val COLOR_ROSE_GOLD_CHEST = Color(0xFFFFF7ED)
private val COLOR_GALAXY_PRIMARY = Color(0xFF1E1B4B)
private val COLOR_GALAXY_CHEST = Color(0xFF67E8F9)

internal fun resolveFoxFurPalette(equippedFur: String): Pair<Color, Color> {
    return when (equippedFur) {
        "fur_snow" -> COLOR_SNOW_PRIMARY to COLOR_SNOW_CHEST
        "fur_obsidian" -> COLOR_OBSIDIAN_PRIMARY to COLOR_OBSIDIAN_CHEST
        "fur_gold" -> COLOR_GOLD_PRIMARY to COLOR_GOLD_CHEST
        "fur_pink" -> COLOR_PINK_PRIMARY to COLOR_PINK_CHEST
        "fur_lavender" -> COLOR_LAVENDER_PRIMARY to COLOR_LAVENDER_CHEST
        "fur_mint" -> COLOR_MINT_PRIMARY to COLOR_MINT_CHEST
        "fur_crimson" -> COLOR_CRIMSON_PRIMARY to COLOR_CRIMSON_CHEST
        "fur_shadow" -> COLOR_SHADOW_PRIMARY to COLOR_SHADOW_CHEST
        "fur_matcha" -> COLOR_MATCHA_PRIMARY to COLOR_MATCHA_CHEST
        "fur_rose_gold" -> COLOR_ROSE_GOLD_PRIMARY to COLOR_ROSE_GOLD_CHEST
        "fur_galaxy" -> COLOR_GALAXY_PRIMARY to COLOR_GALAXY_CHEST
        else -> COLOR_DEFAULT_PRIMARY to COLOR_DEFAULT_CHEST
    }
}

// Dynamic 3-Frame Roaring Golden Dragon Flame (火舌與躍動火星)
internal val DRAGON_AURA_FRAME_0 = listOf(
    PixelItem(2, 14, Color(0xFFDC2626)), PixelItem(3, 13, Color(0xFFEA580C)),
    PixelItem(1, 12, Color(0xFFF59E0B)), PixelItem(2, 11, Color(0xFFFDE047)),
    PixelItem(1, 10, Color(0xFFEA580C)), PixelItem(2, 8, Color(0xFFF59E0B)),
    PixelItem(0, 7, Color(0xFFDC2626)), PixelItem(1, 5, Color(0xFFFDE047)),
    PixelItem(2, 3, Color(0xFFF59E0B)), PixelItem(3, 1, Color(0xFFFEF3C7)),
    PixelItem(13, 14, Color(0xFFDC2626)), PixelItem(12, 13, Color(0xFFEA580C)),
    PixelItem(14, 12, Color(0xFFF59E0B)), PixelItem(13, 11, Color(0xFFFDE047)),
    PixelItem(14, 10, Color(0xFFEA580C)), PixelItem(13, 8, Color(0xFFF59E0B)),
    PixelItem(15, 7, Color(0xFFDC2626)), PixelItem(14, 5, Color(0xFFFDE047)),
    PixelItem(13, 3, Color(0xFFF59E0B)), PixelItem(12, 1, Color(0xFFFEF3C7)),
    PixelItem(8, -1, Color(0xFFFDE047))
)

internal val DRAGON_AURA_FRAME_1 = listOf(
    PixelItem(1, 14, Color(0xFFEA580C)), PixelItem(2, 13, Color(0xFFDC2626)),
    PixelItem(2, 12, Color(0xFFFDE047)), PixelItem(1, 11, Color(0xFFF59E0B)),
    PixelItem(0, 9, Color(0xFFDC2626)), PixelItem(1, 8, Color(0xFFFDE047)),
    PixelItem(2, 6, Color(0xFFEA580C)), PixelItem(1, 4, Color(0xFFF59E0B)),
    PixelItem(2, 2, Color(0xFFFEF3C7)), PixelItem(2, 0, Color(0xFFFDE047)),
    PixelItem(14, 14, Color(0xFFEA580C)), PixelItem(13, 13, Color(0xFFDC2626)),
    PixelItem(13, 12, Color(0xFFFDE047)), PixelItem(14, 11, Color(0xFFF59E0B)),
    PixelItem(15, 9, Color(0xFFDC2626)), PixelItem(14, 8, Color(0xFFFDE047)),
    PixelItem(13, 6, Color(0xFFEA580C)), PixelItem(14, 4, Color(0xFFF59E0B)),
    PixelItem(13, 2, Color(0xFFFEF3C7)), PixelItem(13, 0, Color(0xFFFDE047)),
    PixelItem(7, -2, Color(0xFFFEF3C7))
)

internal val DRAGON_AURA_FRAME_2 = listOf(
    PixelItem(3, 14, Color(0xFFDC2626)), PixelItem(1, 13, Color(0xFFEA580C)),
    PixelItem(2, 12, Color(0xFFF59E0B)), PixelItem(3, 10, Color(0xFFFDE047)),
    PixelItem(1, 9, Color(0xFFEA580C)), PixelItem(2, 7, Color(0xFFF59E0B)),
    PixelItem(1, 6, Color(0xFFDC2626)), PixelItem(2, 4, Color(0xFFFDE047)),
    PixelItem(3, 2, Color(0xFFF59E0B)), PixelItem(1, 1, Color(0xFFFEF3C7)),
    PixelItem(12, 14, Color(0xFFDC2626)), PixelItem(14, 13, Color(0xFFEA580C)),
    PixelItem(13, 12, Color(0xFFF59E0B)), PixelItem(12, 10, Color(0xFFFDE047)),
    PixelItem(14, 9, Color(0xFFEA580C)), PixelItem(13, 7, Color(0xFFF59E0B)),
    PixelItem(14, 6, Color(0xFFDC2626)), PixelItem(13, 4, Color(0xFFFDE047)),
    PixelItem(12, 2, Color(0xFFF59E0B)), PixelItem(14, 1, Color(0xFFFEF3C7)),
    PixelItem(9, -2, Color(0xFFFDE047)), PixelItem(8, 0, Color(0xFFFEF3C7))
)

// Grand Angel Wings with 2-Frame Flapping
internal val ANGEL_WINGS_FRAME_0 = listOf(
    PixelItem(0, 8, Color(0xFFFEF08A)),
    PixelItem(1, 8, Color(0xFFFFFFFF)), PixelItem(2, 8, Color(0xFFFFFFFF)),
    PixelItem(0, 9, Color(0xFFFFFFFF)), PixelItem(1, 9, Color(0xFFE0F2FE)), PixelItem(2, 9, Color(0xFFBAE6FD)),
    PixelItem(0, 10, Color(0xFFFEF08A)), PixelItem(1, 10, Color(0xFFFFFFFF)), PixelItem(2, 10, Color(0xFFE0F2FE)), PixelItem(3, 10, Color(0xFFBAE6FD)),
    PixelItem(1, 11, Color(0xFFFFFFFF)), PixelItem(2, 11, Color(0xFFE0F2FE)), PixelItem(3, 11, Color(0xFFBAE6FD)), PixelItem(4, 11, Color(0xFFBAE6FD)),
    PixelItem(1, 12, Color(0xFFFEF08A)), PixelItem(2, 12, Color(0xFFFFFFFF)), PixelItem(3, 12, Color(0xFFE0F2FE)),
    PixelItem(2, 13, Color(0xFFFFFFFF)),
    PixelItem(15, 8, Color(0xFFFEF08A)),
    PixelItem(14, 8, Color(0xFFFFFFFF)), PixelItem(13, 8, Color(0xFFFFFFFF)),
    PixelItem(15, 9, Color(0xFFFFFFFF)), PixelItem(14, 9, Color(0xFFE0F2FE)), PixelItem(13, 9, Color(0xFFBAE6FD)),
    PixelItem(15, 10, Color(0xFFFEF08A)), PixelItem(14, 10, Color(0xFFFFFFFF)), PixelItem(13, 10, Color(0xFFE0F2FE)), PixelItem(12, 10, Color(0xFFBAE6FD)),
    PixelItem(14, 11, Color(0xFFFFFFFF)), PixelItem(13, 11, Color(0xFFE0F2FE)), PixelItem(12, 11, Color(0xFFBAE6FD)), PixelItem(11, 11, Color(0xFFBAE6FD)),
    PixelItem(14, 12, Color(0xFFFEF08A)), PixelItem(13, 12, Color(0xFFFFFFFF)), PixelItem(12, 12, Color(0xFFE0F2FE)),
    PixelItem(13, 13, Color(0xFFFFFFFF))
)

internal val ANGEL_WINGS_FRAME_1 = listOf(
    PixelItem(14, 9, Color(0xFFFEF08A)),
    PixelItem(13, 9, Color(0xFFFFFFFF)), PixelItem(12, 9, Color(0xFFFFFFFF)),
    PixelItem(15, 10, Color(0xFFFEF08A)), PixelItem(14, 10, Color(0xFFFFFFFF)), PixelItem(13, 10, Color(0xFFE0F2FE)), PixelItem(12, 10, Color(0xFFBAE6FD)),
    PixelItem(15, 11, Color(0xFFFFFFFF)), PixelItem(14, 11, Color(0xFFE0F2FE)), PixelItem(13, 11, Color(0xFFBAE6FD)), PixelItem(12, 11, Color(0xFFBAE6FD)), PixelItem(11, 11, Color(0xFFBAE6FD)),
    PixelItem(14, 12, Color(0xFFFFFFFF)), PixelItem(13, 12, Color(0xFFE0F2FE)), PixelItem(12, 12, Color(0xFFBAE6FD)),
    PixelItem(13, 13, Color(0xFFFEF08A)), PixelItem(12, 13, Color(0xFFFFFFFF))
)

// Phoenix Nine-Heaven Flame Wings (鳳凰九天翼)
internal val PHOENIX_WINGS_FRAME_0 = listOf(
    PixelItem(-1, 7, Color(0xFFFEF08A)), PixelItem(0, 7, Color(0xFFFBBF24)), PixelItem(1, 7, Color(0xFFF97316)),
    PixelItem(-2, 8, Color(0xFFFBBF24)), PixelItem(-1, 8, Color(0xFFF97316)), PixelItem(0, 8, Color(0xFFEF4444)), PixelItem(1, 8, Color(0xFFB91C1C)), PixelItem(2, 8, Color(0xFF991B1B)),
    PixelItem(-2, 9, Color(0xFFFEF08A)), PixelItem(-1, 9, Color(0xFFFBBF24)), PixelItem(0, 9, Color(0xFFF97316)), PixelItem(1, 9, Color(0xFFEF4444)), PixelItem(2, 9, Color(0xFFB91C1C)), PixelItem(3, 9, Color(0xFF991B1B)),
    PixelItem(-1, 10, Color(0xFFFBBF24)), PixelItem(0, 10, Color(0xFFF97316)), PixelItem(1, 10, Color(0xFFEF4444)), PixelItem(2, 10, Color(0xFFB91C1C)), PixelItem(3, 10, Color(0xFF991B1B)), PixelItem(4, 10, Color(0xFF78350F)),
    PixelItem(0, 11, Color(0xFFFEF08A)), PixelItem(1, 11, Color(0xFFFBBF24)), PixelItem(2, 11, Color(0xFFF97316)), PixelItem(3, 11, Color(0xFFEF4444)),
    PixelItem(1, 12, Color(0xFFFBBF24)), PixelItem(2, 12, Color(0xFFF97316)), PixelItem(3, 12, Color(0xFFEF4444)),
    PixelItem(2, 13, Color(0xFFFEF08A)),
    PixelItem(16, 7, Color(0xFFFEF08A)), PixelItem(15, 7, Color(0xFFFBBF24)), PixelItem(14, 7, Color(0xFFF97316)),
    PixelItem(17, 8, Color(0xFFFBBF24)), PixelItem(16, 8, Color(0xFFF97316)), PixelItem(15, 8, Color(0xFFEF4444)), PixelItem(14, 8, Color(0xFFB91C1C)), PixelItem(13, 8, Color(0xFF991B1B)),
    PixelItem(17, 9, Color(0xFFFEF08A)), PixelItem(16, 9, Color(0xFFFBBF24)), PixelItem(15, 9, Color(0xFFF97316)), PixelItem(14, 9, Color(0xFFEF4444)), PixelItem(13, 9, Color(0xFFB91C1C)), PixelItem(12, 9, Color(0xFF991B1B)),
    PixelItem(16, 10, Color(0xFFFBBF24)), PixelItem(15, 10, Color(0xFFF97316)), PixelItem(14, 10, Color(0xFFEF4444)), PixelItem(13, 10, Color(0xFFB91C1C)), PixelItem(12, 10, Color(0xFF991B1B)), PixelItem(11, 10, Color(0xFF78350F)),
    PixelItem(15, 11, Color(0xFFFEF08A)), PixelItem(14, 11, Color(0xFFFBBF24)), PixelItem(13, 11, Color(0xFFF97316)), PixelItem(12, 11, Color(0xFFEF4444)),
    PixelItem(14, 12, Color(0xFFFBBF24)), PixelItem(13, 12, Color(0xFFF97316)), PixelItem(12, 12, Color(0xFFEF4444)),
    PixelItem(13, 13, Color(0xFFFEF08A))
)

internal val PHOENIX_WINGS_FRAME_1 = listOf(
    PixelItem(0, 8, Color(0xFFFEF08A)), PixelItem(1, 8, Color(0xFFFBBF24)), PixelItem(2, 8, Color(0xFFF97316)),
    PixelItem(-1, 9, Color(0xFFFEF08A)), PixelItem(0, 9, Color(0xFFFBBF24)), PixelItem(1, 9, Color(0xFFF97316)), PixelItem(2, 9, Color(0xFFEF4444)), PixelItem(3, 9, Color(0xFFB91C1C)),
    PixelItem(-1, 10, Color(0xFFFBBF24)), PixelItem(0, 10, Color(0xFFF97316)), PixelItem(1, 10, Color(0xFFEF4444)), PixelItem(2, 10, Color(0xFFB91C1C)), PixelItem(3, 10, Color(0xFF991B1B)), PixelItem(4, 10, Color(0xFF78350F)),
    PixelItem(0, 11, Color(0xFFFEF08A)), PixelItem(1, 11, Color(0xFFFBBF24)), PixelItem(2, 11, Color(0xFFF97316)), PixelItem(3, 11, Color(0xFFEF4444)), PixelItem(4, 11, Color(0xFFB91C1C)),
    PixelItem(1, 12, Color(0xFFFEF08A)), PixelItem(2, 12, Color(0xFFFBBF24)), PixelItem(3, 12, Color(0xFFF97316)), PixelItem(4, 12, Color(0xFFEF4444)),
    PixelItem(2, 13, Color(0xFFFEF08A)), PixelItem(3, 13, Color(0xFFFBBF24)),
    PixelItem(15, 8, Color(0xFFFEF08A)), PixelItem(14, 8, Color(0xFFFBBF24)), PixelItem(13, 8, Color(0xFFF97316)),
    PixelItem(16, 9, Color(0xFFFEF08A)), PixelItem(15, 9, Color(0xFFFBBF24)), PixelItem(14, 9, Color(0xFFF97316)), PixelItem(13, 9, Color(0xFFEF4444)), PixelItem(12, 9, Color(0xFFB91C1C)),
    PixelItem(16, 10, Color(0xFFFBBF24)), PixelItem(15, 10, Color(0xFFF97316)), PixelItem(14, 10, Color(0xFFEF4444)), PixelItem(13, 10, Color(0xFFB91C1C)), PixelItem(12, 10, Color(0xFF991B1B)), PixelItem(11, 10, Color(0xFF78350F)),
    PixelItem(15, 11, Color(0xFFFEF08A)), PixelItem(14, 11, Color(0xFFFBBF24)), PixelItem(13, 11, Color(0xFFF97316)), PixelItem(12, 11, Color(0xFFEF4444)), PixelItem(11, 11, Color(0xFFB91C1C)),
    PixelItem(14, 12, Color(0xFFFEF08A)), PixelItem(13, 12, Color(0xFFFBBF24)), PixelItem(12, 12, Color(0xFFF97316)), PixelItem(11, 12, Color(0xFFEF4444)),
    PixelItem(13, 13, Color(0xFFFEF08A)), PixelItem(12, 13, Color(0xFFFBBF24))
)
