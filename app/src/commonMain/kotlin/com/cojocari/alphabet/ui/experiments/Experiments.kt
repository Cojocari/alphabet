package com.cojocari.alphabet.ui.experiments

import com.cojocari.alphabet.i18n.Language

/**
 * The home experiments: real science to do in the kitchen with a grown-up. Each has the same pages
 * (see [ExperimentScreen]): what you need, the steps one by one, then "Wow!" and why it happens.
 * Everything is written, nothing is spoken (Adrian, 2026-12-29): a parent reads it out.
 * The first [FreeExperiments] are free, the rest come with the unlock, so the order matters.
 */
enum class Exp(vararg val needs: Need) {
    LavaLamp(Need.Glass, Need.Water, Need.Dye, Need.Oil, Need.Salt),
    Volcano(Need.Dough, Need.Cup, Need.Soda, Need.Soap, Need.Dye, Need.Vinegar),
    MagicMilk(Need.Plate, Need.Milk, Need.Dye, Need.Bud, Need.Soap),
    WalkingWater(Need.ThreeGlasses, Need.Water, Need.Dye, Need.Towel),
    FloatingEgg(Need.TwoGlasses, Need.Water, Need.Salt, Need.Spoon, Need.Egg),
    RunawayPepper(Need.Bowl, Need.Water, Need.Pepper, Need.Soap),
    RainCloud(Need.Jar, Need.Water, Need.Foam, Need.Dye),
    CandyRainbow(Need.Plate, Need.Candy, Need.WarmWater),
    BalloonRocket(Need.Balloon, Need.Straw, Need.Thread, Need.Tape),
    MagicBalloon(Need.Bottle, Need.Vinegar, Need.Soda, Need.Balloon),
    Oobleck(Need.Bowl, Need.Starch, Need.Water),
    DancingRaisins(Need.Glass, Need.Fizzy, Need.Raisins),
    CupPhone(Need.PaperCups, Need.Thread, Need.Pencil),
    SecretMessage(Need.Paper, Need.Crayon, Need.Paints),
    ColourTower(Need.Glass, Need.Honey, Need.Soap, Need.Water, Need.Dye, Need.Oil),
    BouncyEgg(Need.Glass, Need.Egg, Need.Vinegar),
    PaperFlowers(Need.Paper, Need.Scissors, Need.Bowl, Need.Water),
    IceFishing(Need.Bowl, Need.Water, Need.Ice, Need.Thread, Need.Salt),
    Catapult(Need.Sticks, Need.Bands, Need.Cap, Need.Tape, Need.Pompom),
    BubbleSnake(Need.Bottle, Need.Sock, Need.Soap, Need.Water, Need.Scissors),
    OrangeVest(Need.Orange, Need.Bowl, Need.Water),
    BottleTornado(Need.Bottle, Need.Water, Need.Soap, Need.Glitter),
    GlassMusic(Need.FiveGlasses, Need.Water, Need.Dye, Need.Spoon),
    ButterJar(Need.Jar, Need.Cream, Need.Bread),
    FoilBoat(Need.Foil, Need.Bowl, Need.Water, Need.Coins),
    PaperButterflies(Need.Balloon, Need.Napkin, Need.Wool, Need.Scissors),
    CabbageColours(Need.Cabbage, Need.Bowl, Need.WarmWater, Need.ThreeGlasses, Need.Lemon, Need.Soda),
    UpsideDownWater(Need.Glass, Need.Water, Need.Card),
    MagnetFishing(Need.Glass, Need.Water, Need.Clip, Need.Magnet),
    ColourFlower(Need.Flower, Need.Glass, Need.Water, Need.Dye, Need.Scissors),
    JumpingRice(Need.Bowl, Need.Film, Need.Rice, Need.Pan, Need.Spoon),
    BouncyBubble(Need.Glass, Need.Water, Need.Soap, Need.Sugar, Need.Glove, Need.Straw),
    IceDig(Need.Toy, Need.Bowl, Need.Water, Need.Salt, Need.Tray, Need.Spoon),
    GlassRainbow(Need.Glass, Need.Water, Need.Paper, Need.Sun),
    RampRace(Need.Car, Need.Board, Need.Books, Need.Cloth),
    SoapBoat(Need.Card, Need.Tray, Need.Water, Need.Bud, Need.Soap, Need.Scissors),
    MarkerColours(Need.Filter, Need.Marker, Need.Glass, Need.Water),
    BeanSprout(Need.Jar, Need.Towel, Need.Bean, Need.Water),
    MagicArrow(Need.Paper, Need.Marker, Need.Glass, Need.Water),
    Parachute(Need.Napkin, Need.Thread, Need.Tape, Need.Toy),
    ShinyCoins(Need.Coins, Need.Bowl, Need.Vinegar, Need.Salt, Need.Spoon),
    DryPaper(Need.Glass, Need.Napkin, Need.Bowl, Need.Water),
    ColourSpinner(Need.Card, Need.Paints, Need.Pencil, Need.Scissors),
    PaperHelicopter(Need.Paper, Need.Clip, Need.Scissors),
    BendingWater(Need.Comb, Need.Wool, Need.Tap),
    PaperBridge(Need.Books, Need.Paper, Need.Coins),
    SaltCrystals(Need.Glass, Need.WarmWater, Need.Salt, Need.DarkPaper, Need.Tray),
    AppleGuard(Need.Apple, Need.Lemon, Need.Plate),
    PineCone(Need.Cones, Need.Bowl, Need.Water),
    Sundial(Need.Stick, Need.Pot, Need.Stones, Need.Sun),
    ;

    val isFree get() = ordinal < FreeExperiments

    /** What you make here is food; everywhere else the mixtures must not be tasted. */
    val edible get() = this == ButterJar || this == AppleGuard
}

const val FreeExperiments = 10

/** Something to fetch from the kitchen; drawn by `Stage.need`. */
enum class Need(val en: String, val ro: String) {
    Glass("a tall glass", "un pahar înalt"),
    TwoGlasses("2 glasses", "2 pahare"),
    ThreeGlasses("3 glasses", "3 pahare"),
    Cup("a small cup", "un păhărel"),
    Jar("a clear jar", "un borcan"),
    Plate("a white plate", "o farfurie albă"),
    Bowl("a bowl", "un castron"),
    Bottle("a clear plastic bottle", "o sticlă de plastic"),
    Water("water", "apă"),
    WarmWater("warm water", "apă călduță"),
    Fizzy("sparkling water", "apă minerală"),
    Oil("cooking oil", "ulei"),
    Salt("salt", "sare"),
    Soda("baking soda", "bicarbonat"),
    Vinegar("vinegar", "oțet"),
    Soap("dish soap", "detergent de vase"),
    Dye("food colouring", "colorant alimentar"),
    Milk("milk", "lapte"),
    Bud("a cotton bud", "un bețișor de urechi"),
    Towel("kitchen paper", "hârtie de bucătărie"),
    Candy("coloured candies", "bomboane colorate"),
    Raisins("raisins", "stafide"),
    Spoon("a spoon", "o lingură"),
    Egg("a raw egg", "un ou crud"),
    Pepper("ground pepper", "piper măcinat"),
    Foam("shaving foam", "spumă de ras"),
    Honey("honey", "miere"),
    Balloon("a balloon", "un balon"),
    Dough("playdough", "plastilină"),
    Paper("white paper", "hârtie albă"),
    Crayon("a white wax crayon", "o cretă cerată albă"),
    Paints("watercolours", "acuarele"),
    Flower("a white flower", "o floare albă"),
    Ice("an ice cube", "un cub de gheață"),
    Thread("a piece of string", "o sfoară"),
    Wool("a woolly jumper", "un pulover de lână"),
    Bean("a dry bean", "un bob de fasole"),
    Orange("an orange", "o portocală"),
    Glitter("glitter", "sclipici"),
    Napkin("a thin paper napkin", "un șervețel subțire"),
    Starch("cornflour", "amidon de porumb"),
    Cream("whipping cream", "smântână lichidă pentru frișcă"),
    Bread("bread", "pâine"),
    Straw("a straw", "un pai"),
    Tape("sticky tape", "bandă adezivă"),
    PaperCups("2 paper cups", "2 pahare de hârtie"),
    FiveGlasses("5 glasses", "5 pahare"),
    Books("books", "cărți"),
    Coins("coins", "monede"),
    Foil("kitchen foil", "folie de aluminiu"),
    Card("thin card", "carton subțire"),
    Tray("a tray", "o tavă"),
    Cabbage("red cabbage", "varză roșie"),
    Lemon("a lemon", "o lămâie"),
    DarkPaper("dark paper", "hârtie închisă la culoare"),
    Toy("a toy", "o jucărie"),
    Stick("a stick", "un băț"),
    Pot("a pot of sand", "un ghiveci cu nisip"),
    Stones("small stones", "pietre mici"),
    Sun("a sunny day", "o zi cu soare"),
    Pencil("a short pencil", "un creion scurt"),
    Sock("an old sock", "o șosetă veche"),
    Sugar("sugar", "zahăr"),
    Glove("a woolly glove", "o mănușă de lână"),
    Clip("a metal paper clip", "o agrafă de metal"),
    Scissors("scissors", "foarfecă"),
    Sticks("7 wooden sticks", "7 bețe de lemn"),
    Bands("rubber bands", "elastice"),
    Cap("a bottle cap", "un capac de sticlă"),
    Pompom("a soft pompom", "un pompon moale"),
    Car("a toy car", "o mașinuță"),
    Board("a board", "o scândură"),
    Cloth("a towel", "un prosop"),
    Comb("a plastic comb", "un pieptene de plastic"),
    Tap("a tap", "un robinet"),
    Marker("a black marker", "o cariocă neagră"),
    Apple("an apple", "un măr"),
    Cones("2 pine cones", "2 conuri de brad"),
    Magnet("a big magnet", "un magnet mare"),
    Filter("a coffee filter", "un filtru de cafea"),
    Film("cling film", "folie alimentară"),
    Rice("grains of rice", "boabe de orez"),
    Pan("a metal pan", "o tigaie de metal"),
}

/** [steps] are the things to do, [wow] what you then see, [why] the science, [care] what the grown-up watches out for. */
class ExpText(val title: String, val steps: List<String>, val wow: String, val why: String, val care: String)

/** The words around the experiments. */
class ExpWords(
    val need: String, val wow: String, val why: String, val back: String, val start: String, val next: String,
    val again: String, val done: String, val adult: String, val noTaste: String, val step: (Int, Int) -> String,
)

private val WordsEn = ExpWords(
    "You need", "Wow!", "Why?", "Back", "Start", "Next", "Again", "Done",
    "Always with a grown-up.", "Don't taste the mixtures.",
) { n, of -> "Step $n of $of" }

private val WordsRo = ExpWords(
    "Ai nevoie de", "Uau!", "De ce?", "Înapoi", "Începem", "Mai departe", "Încă o dată", "Gata",
    "Mereu împreună cu un adult.", "Nu gusta amestecurile.",
) { n, of -> "Pasul $n din $of" }

fun Exp.text(language: Language): ExpText = (if (language == Language.Romanian) ExperimentsRo else ExperimentsEn).getValue(this)
fun Need.text(language: Language): String = if (language == Language.Romanian) ro else en
val Language.expWords: ExpWords get() = if (this == Language.Romanian) WordsRo else WordsEn
