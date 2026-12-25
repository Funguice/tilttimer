package com.example.pet

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import com.example.R
import com.example.widget.FoxSnapshotHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray

enum class ItemCategory(@StringRes val titleRes: Int, val title: String) {
    ACCESSORY(R.string.shop_cat_accessory, "小配件"),
    HEADWEAR(R.string.shop_cat_headwear, "頭飾"),
    PET(R.string.shop_cat_pet, "寵物"),
    POSE(R.string.shop_cat_pose, "姿勢"),
    OUTFIT(R.string.shop_cat_outfit, "整套服裝"),
    FUR(R.string.shop_cat_fur, "稀有毛色"),
    LEGENDARY(R.string.shop_cat_legendary, "傳說級"),
    WIDGET_BG(R.string.shop_cat_widget_bg, "小工具背景"),
    WIDGET_BORDER(R.string.shop_cat_widget_border, "小工具外框"),
    CLICK_EFFECT(R.string.shop_cat_click_effect, "點擊特效")
}

data class ShopItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val price: Int,
    val iconEmoji: String,
    val description: String
)

class PetShopManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("pet_shop_prefs", Context.MODE_PRIVATE)

    val allItems = listOf(
        // 小配件 (400 - 2,800 代幣)
        ShopItem("bowtie", "經典紅領結", ItemCategory.ACCESSORY, 400, "🎀", "紳士優雅的高級立體紅絲絨領結，配有精緻金屬飾扣"),
        ShopItem("scarf", "暖心圍巾", ItemCategory.ACCESSORY, 600, "🧣", "在寒冬陪伴專注的柔軟條紋圍巾"),
        ShopItem("bell", "金色鈴鐺", ItemCategory.ACCESSORY, 800, "🔔", "走動時散發柔和微光的祈福小鈴鐺"),
        ShopItem("backpack", "冒險小背包", ItemCategory.ACCESSORY, 1000, "🎒", "裝滿專注收穫的復古皮革背包"),
        ShopItem("lantern_charm", "神社御守結", ItemCategory.ACCESSORY, 1800, "🎐", "紅白注連繩結搭配開運金框御守，垂掛流蘇祈福守護專注"),
        ShopItem("cape_starlight", "星夜小斗篷", ItemCategory.ACCESSORY, 2800, "🧣", "點綴星辰銀絲與金月別針的深藍天鵝絨短斗篷"),

        // 頭飾 (800 - 4,200 代幣)
        ShopItem("flower", "櫻花小花", ItemCategory.HEADWEAR, 800, "🌸", "純淨淡雅的粉色小櫻花"),
        ShopItem("wizard_hat", "魔法巫師帽", ItemCategory.HEADWEAR, 1200, "🧙‍♂️", "散發專注魔力的星空法師帽"),
        ShopItem("sunglasses", "酷黑墨鏡", ItemCategory.HEADWEAR, 1500, "🕶️", "極度冷靜沈著的自律墨鏡"),
        ShopItem("crown", "璀璨皇冠", ItemCategory.HEADWEAR, 2000, "👑", "象徵堅持到極限的王者之冠"),
        ShopItem("party_hat", "彩色派對帽", ItemCategory.HEADWEAR, 2500, "🎉", "充滿歡慶氣息的繽紛派對帽"),
        ShopItem("beret", "畫家貝雷帽", ItemCategory.HEADWEAR, 2600, "🎨", "斜戴在頭頂的法式暖紅羊毛貝雷帽，充滿文藝創作氣息"),
        ShopItem("angel_bow", "絲絨大蝴蝶結", ItemCategory.HEADWEAR, 3000, "🎀", "鑲嵌珍珠的立體玫粉大絲絨蝴蝶結，優雅可愛"),
        ShopItem("fox_mask", "祭典天狐面具", ItemCategory.HEADWEAR, 3200, "🎭", "側面佩戴的傳統祭典純白狐面，繪有緋紅靈紋"),
        ShopItem("headphones", "霓虹電競耳機", ItemCategory.HEADWEAR, 3800, "🎧", "閃耀青紫雙色RGB光效的專業頭戴式耳機，沉浸專注零干擾"),
        ShopItem("chef_hat", "法式主廚帽", ItemCategory.HEADWEAR, 4200, "👨‍🍳", "挺拔蓬鬆的純白多褶高禮帽，展現大師級職人精神"),

        // 飛行寵物 (4,000 - 22,000 代幣)
        ShopItem("pet_bluebird", "青鳥信使", ItemCategory.PET, 4000, "🐦", "象徵專注與好運的青翠小鳥，輕快展翅同行"),
        ShopItem("pet_slime", "晶瑩史萊姆", ItemCategory.PET, 4500, "🧪", "透亮Q彈的水晶翡翠史萊姆，歡快彈跳飄浮"),
        ShopItem("pet_ghost", "甜心小幽靈", ItemCategory.PET, 5000, "👻", "圓滾滾漂浮在空中的溫柔半透明小幽靈"),
        ShopItem("pet_bat", "酷黑小蝠寶", ItemCategory.PET, 5500, "🦇", "俏皮拍打紫色雙翼的小蝙蝠，攜帶暗夜好運"),
        ShopItem("pet_fairy", "森林光靈", ItemCategory.PET, 6000, "🧚‍♀️", "輕盈靈巧的森林妖精，身旁翩翩起舞灑落星塵微光"),
        ShopItem("pet_cat_angel", "飛天天使貓", ItemCategory.PET, 7500, "🐱", "戴著小光環拍打白翼的呆萌天使貓，帶來治癒力量"),
        ShopItem("pet_dragon", "小金龍", ItemCategory.PET, 8000, "🐲", "威武靈動的金色幼龍，拍打雙翼在身邊飛行守護"),
        ShopItem("pet_shiba_cloud", "雲朵柴犬", ItemCategory.PET, 8500, "🐕", "騎乘在柔軟綿密雲朵上的微笑柴柴，飄浮陪伴著你"),
        ShopItem("pet_ufo", "星際小幽浮", ItemCategory.PET, 9000, "🛸", "好奇眨著三色信號燈的小飛碟，貼身巡航護衛"),
        ShopItem("pet_phoenix", "赤焰鳳凰", ItemCategory.PET, 10000, "🦅", "浴火重生的熾熱鳳凰，拍打火紅羽翼灑落金燦輝彩"),
        ShopItem("pet_moon_rabbit", "騎月萌兔", ItemCategory.PET, 11000, "🐰", "依偎在璀璨黃色彎月上的玉兔，靜靜散發皎潔月光"),
        ShopItem("pet_owl", "星空貓頭鷹", ItemCategory.PET, 11500, "🦉", "擁有金黃大眼與深靛羽翼的智慧夜梟，守護深夜讀書時光"),
        ShopItem("pet_koi_lantern", "錦鯉花燈", ItemCategory.PET, 12500, "🎏", "散發溫暖金紅燈光的傳統錦鯉紙燈籠，悠游帶來年年好運"),
        ShopItem("pet_sakura_butterfly", "櫻舞幻蝶", ItemCategory.PET, 13500, "🦋", "振翅綻放粉色珠光的夢幻大蝴蝶，翩然領舞身旁"),
        ShopItem("pet_astronaut_duck", "太空鴨鴨", ItemCategory.PET, 14000, "🚀", "戴著透明氧氣頭罩與小噴射背包的呆萌黃色太空鴨"),
        ShopItem("pet_kitsune_spirit", "九尾妖狐靈", ItemCategory.PET, 15000, "🦊", "眉心繪有神紋、展開靈尾飄浮守護的迷你雪白神使狐"),
        ShopItem("pet_celestial_whale", "星海小藍鯨", ItemCategory.PET, 22000, "🐋", "腹藏繁星點點、頭頂噴出星塵水柱的夢幻深海藍鯨"),

        // 姿勢 (2,500 - 16,000 代幣)
        ShopItem("pose_sit_wave", "熱情招手", ItemCategory.POSE, 2500, "👋", "俏皮舉起小爪子搖晃招手，散發滿滿熱情元氣"),
        ShopItem("pose_loaf", "貓貓母雞蹲", ItemCategory.POSE, 3500, "🍞", "爪子收在身下縮成一顆圓滾滾小麵包，尾巴輕柔擺動"),
        ShopItem("pose_deepsleep", "熟睡毛毯", ItemCategory.POSE, 4000, "😴", "蓋著舒適保暖的藍色小羽絨被，甜甜酣睡起伏"),
        ShopItem("pose_stretch", "元氣伸懶腰", ItemCategory.POSE, 4500, "🐾", "雙爪向前舒展、翹起毛茸茸屁股的舒壓姿勢"),
        ShopItem("pose_pillow", "粉紅軟枕", ItemCategory.POSE, 5000, "🛌", "依偎在蓬鬆粉嫩小枕頭上，做著專注美夢"),
        ShopItem("pose_belly_rub", "翻肚討摸", ItemCategory.POSE, 5500, "🦊", "四腳朝天仰躺翻肚肚、小爪子輕輕揮動的極致撒嬌"),
        ShopItem("pose_tea_time", "悠閒下午茶", ItemCategory.POSE, 6000, "☕", "乖巧端坐捧著熱氣騰騰的香濃茶杯，享受寧靜片刻"),
        ShopItem("pose_meditate", "禪意冥想", ItemCategory.POSE, 6500, "🧘", "盤坐於璀璨金蓮花座上、頂浮智慧神聖光芒"),
        ShopItem("pose_book_study", "學霸讀書", ItemCategory.POSE, 7000, "📖", "戴著金框小眼鏡趴在古老魔法書前認真閱讀"),
        ShopItem("pose_dive_snow", "跳雪倒栽蔥", ItemCategory.POSE, 8000, "❄️", "經典野生狐狸捕獵倒栽在雪堆中，翹起屁屁與搖擺尾巴"),
        ShopItem("pose_picnic_bento", "野餐飯糰", ItemCategory.POSE, 8500, "🍙", "坐在紅白格紋野餐墊上，幸福地雙爪捧著海苔大飯糰大快朵頤"),
        ShopItem("pose_kotatsu", "暖呼呼被爐", ItemCategory.POSE, 10000, "🍊", "鑽進鋪著紅白格紋棉被的木質暖爐桌下打盹，桌上還擺著金黃橘子"),
        ShopItem("pose_stargaze", "星空望遠鏡", ItemCategory.POSE, 11500, "🔭", "架好木製三腳架與深藍黃銅天文望遠鏡，聚精會神仰望閃耀星辰"),
        ShopItem("pose_guitar", "民謠吉他手", ItemCategory.POSE, 13000, "🎸", "抱著原木民謠吉他忘情撥弦彈唱，音符隨節奏跳躍飛舞"),
        ShopItem("pose_onsen", "溫泉泡湯", ItemCategory.POSE, 14500, "♨️", "頭頂疊著小毛巾泡在熱氣嫋嫋的檜木露天溫泉池中，紅著臉頰徹底放鬆"),
        ShopItem("pose_gaming", "電競宅狐", ItemCategory.POSE, 16000, "🎮", "面對霓虹RGB電競燈條書桌與藍光螢幕全神貫注敲擊鍵盤"),

        // 整套服裝 (3,000 - 14,000 代幣)
        ShopItem("detective", "英倫偵探披風", ItemCategory.OUTFIT, 3000, "🕵️", "嚴謹沈著的經典毛呢披風"),
        ShopItem("peter_pan", "彼得潘童話裝", ItemCategory.OUTFIT, 3500, "🧚‍♂️", "經典綠色冒險帽子與尖葉綠衣，搭配棕色皮帶與經典紅羽毛"),
        ShopItem("king_robe", "皇家禮服", ItemCategory.OUTFIT, 4500, "🤴", "尊貴優雅的深紅絨布禮服"),
        ShopItem("kimono", "典雅和服", ItemCategory.OUTFIT, 5000, "👘", "優雅大方的深藍經典和服"),
        ShopItem("shrine_miko", "緋袴巫女服", ItemCategory.OUTFIT, 8000, "⛩️", "純白千早配上正統緋紅和式寬袴與金飾髮帶，莊嚴靈動"),
        ShopItem("astronaut", "星際太空衣", ItemCategory.OUTFIT, 9000, "👨‍🚀", "配備維生指示燈與透明圓頂太空頭盔的純白星際探索服"),
        ShopItem("samurai", "武士黑甲冑", ItemCategory.OUTFIT, 11500, "⚔️", "黑曜鎧甲搭配黃金鍬形兜與赤繩結，威風凜凜的專注守護者"),
        ShopItem("phantom_thief", "怪盜紳士裝", ItemCategory.OUTFIT, 14000, "🎩", "墨黑燕尾服綴以赤紅胸花，搭配高禮帽與神祕白色眼罩"),

        // 稀有毛色 (6,000 - 16,000 代幣)
        ShopItem("fur_snow", "白銀雪狐皮", ItemCategory.FUR, 6000, "❄️", "晶瑩剔透的純白極地毛色"),
        ShopItem("fur_gold", "帝王金狐皮", ItemCategory.FUR, 7500, "👑", "象徵至高專注成就的尊榮璀璨純金毛色"),
        ShopItem("fur_obsidian", "曜石黑狐皮", ItemCategory.FUR, 8000, "🖤", "深邃神祕的冷酷黑夜毛色"),
        ShopItem("fur_lavender", "紫晶星夜皮", ItemCategory.FUR, 8500, "🔮", "如星夜般深邃優雅的薰衣草紫晶毛色"),
        ShopItem("fur_mint", "薄荷極光皮", ItemCategory.FUR, 9000, "🍃", "清爽靈動的薄荷青翠毛色"),
        ShopItem("fur_crimson", "赤焰熱血皮", ItemCategory.FUR, 9500, "🔥", "如烈火般燃燒、充滿無畏熱情的赤焰紅毛色"),
        ShopItem("fur_pink", "櫻粉甜心皮", ItemCategory.FUR, 10000, "🌸", "如夢似幻的粉嫩櫻花毛色"),
        ShopItem("fur_matcha", "宇治抹茶皮", ItemCategory.FUR, 11000, "🍵", "沉靜溫潤的京都抹茶綠搭配嫩芽奶油胸毛，充滿茶道禪意"),
        ShopItem("fur_shadow", "幽靈幻影皮", ItemCategory.FUR, 12000, "👻", "帶著青藍幽光的透明幻影透明毛色"),
        ShopItem("fur_rose_gold", "玫瑰鎏金皮", ItemCategory.FUR, 14500, "🌹", "優雅柔和的暖玫瑰粉金搭配絲緞香檳白，宛如奢華珠寶"),
        ShopItem("fur_galaxy", "星雲極光皮", ItemCategory.FUR, 16000, "🌠", "深邃午夜星河藍紫毛色閃耀極光青胸毛，宛如宇宙化身"),

        // 傳說級 (18,000 - 55,000 代幣)
        ShopItem("wings", "天使羽翼", ItemCategory.LEGENDARY, 18000, "🪽", "多層次純白神聖光之羽翼，輕柔拍打綻放聖光"),
        ShopItem("sakura_bloom", "櫻花落羽風暴", ItemCategory.LEGENDARY, 22000, "🌸", "環繞小狐狸旋轉飄落的夢幻櫻花花瓣與粉色魔法氣旋"),
        ShopItem("halo", "星河光環", ItemCategory.LEGENDARY, 25000, "✨", "自律大師專屬的璀璨金色光環"),
        ShopItem("cyber_matrix", "賽博立體矩陣", ItemCategory.LEGENDARY, 28000, "⚡", "充滿未來科技感的全息青藍科幻幾何光圈與數字粒子矩陣"),
        ShopItem("dragon_aura", "金色氣焰", ItemCategory.LEGENDARY, 30000, "🔥", "周身如烈火般升騰飄動的熾熱金紅專注氣焰"),
        ShopItem("phoenix_wings", "鳳凰九天翼", ItemCategory.LEGENDARY, 35000, "🪶", "熾熱如太陽般燃燒的金紅鳳凰羽翼，拍打時翻滾著炫目烈焰粒子"),
        ShopItem("abyssal_crown", "深淵星核王權", ItemCategory.LEGENDARY, 38000, "🌌", "懸浮於頭頂的曜黑紫晶至尊王冠，伴隨宇宙星雲引力波紋"),
        ShopItem("starfall_orbit", "十二星辰軌跡", ItemCategory.LEGENDARY, 45000, "🌠", "環繞周身運行的雙星流星、迷你行星與璀璨星塵光環"),
        ShopItem("kitsune_nine_tails", "神聖九尾光輪", ItemCategory.LEGENDARY, 55000, "🦊", "背後華麗綻放的傳說九條靈狐神尾，尾尖閃耀金櫻與靈焰光輝"),

        // 小工具背景 (8,000 - 16,000 代幣)
        ShopItem("wbg_black", "純黑靜謐", ItemCategory.WIDGET_BG, 0, "🖤", "極簡純黑夜色，沉靜純粹專注"),
        ShopItem("wbg_starry", "璀璨星空", ItemCategory.WIDGET_BG, 10000, "🌌", "點綴著繁星與銀河的深邃夜空，星光閃爍動畫"),
        ShopItem("wbg_forest", "晨曦森林", ItemCategory.WIDGET_BG, 12000, "🌲", "充滿生機的翠綠森林，螢火蟲漫舞動畫"),
        ShopItem("wbg_cloud", "夢幻雲海", ItemCategory.WIDGET_BG, 8000, "☁️", "粉紫交織的黃昏雲端，雲朵緩緩飄動動畫"),
        ShopItem("wbg_cyber", "霓虹賽博", ItemCategory.WIDGET_BG, 15000, "🌃", "充滿科幻感的藍紫霓虹光影，賽博掃描線動畫"),
        ShopItem("wbg_sunset", "日落霞光", ItemCategory.WIDGET_BG, 8000, "🌅", "暖橙與紫霞交織的夕陽暮色，落日暈影動畫"),
        ShopItem("wbg_matrix_rain", "黑客雨陣", ItemCategory.WIDGET_BG, 12000, "💻", "極客純黑底色與綠光數據流，矩陣代碼雨下落動畫"),
        ShopItem("wbg_sakura_garden", "夜櫻神宮", ItemCategory.WIDGET_BG, 14000, "🌸", "靜謐神聖的深藍粉紫夜櫻花園，浪漫花瓣飄落動畫"),
        ShopItem("wbg_underwater", "深海藍鯨", ItemCategory.WIDGET_BG, 15000, "🌊", "深邃神秘的湛藍海洋，海底光斑與氣泡沉浮動畫"),
        ShopItem("wbg_volcano", "熾熱火山", ItemCategory.WIDGET_BG, 16000, "🌋", "熱情燃燒的熔岩黑紅金景致，跳動火星微光動畫"),

        // 小工具外框 (0 - 9,000 代幣)
        ShopItem("wborder_default", "跟隨毛色", ItemCategory.WIDGET_BORDER, 0, "🦊", "依照目前小狐狸的毛色自動搭配外框顏色"),
        ShopItem("wborder_white", "極簡純白", ItemCategory.WIDGET_BORDER, 2000, "🤍", "乾淨俐落的純白亮邊框"),
        ShopItem("wborder_black", "曜石純黑", ItemCategory.WIDGET_BORDER, 2000, "🖤", "低調沉穩的深墨黑質感邊框"),
        ShopItem("wborder_gold", "榮耀鎏金", ItemCategory.WIDGET_BORDER, 4000, "✨", "閃耀金屬光澤的尊榮金邊框"),
        ShopItem("wborder_sakura", "櫻花粉框", ItemCategory.WIDGET_BORDER, 4000, "🌸", "柔和甜美的櫻花粉彩邊框"),
        ShopItem("wborder_mint", "薄荷青綠", ItemCategory.WIDGET_BORDER, 4000, "🍃", "清新舒適的薄荷翡翠邊框"),
        ShopItem("wborder_sky", "晴空湛藍", ItemCategory.WIDGET_BORDER, 4500, "🩵", "通透明亮的晴空天藍邊框"),
        ShopItem("wborder_lavender", "薰衣紫晶", ItemCategory.WIDGET_BORDER, 5000, "💜", "優雅沉靜的紫晶星夜邊框"),
        ShopItem("wborder_crimson", "緋紅赤焰", ItemCategory.WIDGET_BORDER, 5500, "❤️", "醒目熱血的緋紅能量邊框"),
        ShopItem("wborder_neon", "霓虹電青", ItemCategory.WIDGET_BORDER, 6500, "💠", "科技感十足的電青雙色漸層邊框"),
        ShopItem("wborder_aurora", "極光幻彩", ItemCategory.WIDGET_BORDER, 9000, "🌈", "湛藍、紫晶與玫粉交織的夢幻極光漸層邊框"),

        // 點擊特效 (500 - 5,000 代幣)
        ShopItem("click_heart", "愛心泡泡", ItemCategory.CLICK_EFFECT, 500, "💖", "基礎愛心氣泡"),
        ShopItem("click_star", "閃亮星芒", ItemCategory.CLICK_EFFECT, 1500, "🌟", "觸碰時迸發的閃爍星芒"),
        ShopItem("click_spark", "魔法火花", ItemCategory.CLICK_EFFECT, 2500, "✨", "華麗的金色魔法火花特效"),
        ShopItem("click_bubble", "七彩泡泡", ItemCategory.CLICK_EFFECT, 3500, "🫧", "飄散的夢幻七彩肥皂泡"),
        ShopItem("click_lightning", "電流激盪", ItemCategory.CLICK_EFFECT, 5000, "⚡", "帥氣十足的電流激盪效果")
    )

    private val _ownedItemIds = MutableStateFlow(loadOwnedIds())
    val ownedItemIds: StateFlow<Set<String>> = _ownedItemIds.asStateFlow()

    private val _equippedAccessory = MutableStateFlow(prefs.getString(KEY_EQUIPPED_ACCESSORY, null))
    val equippedAccessory: StateFlow<String?> = _equippedAccessory.asStateFlow()

    private val _equippedHeadwear = MutableStateFlow(prefs.getString(KEY_EQUIPPED_HEADWEAR, null))
    val equippedHeadwear: StateFlow<String?> = _equippedHeadwear.asStateFlow()

    private val _equippedPose = MutableStateFlow(prefs.getString(KEY_EQUIPPED_POSE, null))
    val equippedPose: StateFlow<String?> = _equippedPose.asStateFlow()

    private val _equippedPets = MutableStateFlow<Set<String>>(loadEquippedPets())
    val equippedPets: StateFlow<Set<String>> = _equippedPets.asStateFlow()

    private val _equippedPet = MutableStateFlow(_equippedPets.value.firstOrNull())
    val equippedPet: StateFlow<String?> = _equippedPet.asStateFlow()

    private val _equippedFur = MutableStateFlow(prefs.getString(KEY_EQUIPPED_FUR, "default") ?: "default")
    val equippedFur: StateFlow<String> = _equippedFur.asStateFlow()

    private val _equippedLegendary = MutableStateFlow(prefs.getString(KEY_EQUIPPED_LEGENDARY, null))
    val equippedLegendary: StateFlow<String?> = _equippedLegendary.asStateFlow()

    private val _equippedWidgetBg = MutableStateFlow(prefs.getString(KEY_EQUIPPED_WIDGET_BG, "wbg_black") ?: "wbg_black")
    val equippedWidgetBg: StateFlow<String> = _equippedWidgetBg.asStateFlow()

    private val _equippedWidgetBorder = MutableStateFlow(prefs.getString(KEY_EQUIPPED_WIDGET_BORDER, "wborder_default") ?: "wborder_default")
    val equippedWidgetBorder: StateFlow<String> = _equippedWidgetBorder.asStateFlow()

    private val _widgetBorderThickness = MutableStateFlow(
        prefs.getInt(KEY_WIDGET_BORDER_THICKNESS, DEFAULT_WIDGET_BORDER_THICKNESS)
            .coerceIn(MIN_WIDGET_BORDER_THICKNESS, MAX_WIDGET_BORDER_THICKNESS)
    )
    val widgetBorderThickness: StateFlow<Int> = _widgetBorderThickness.asStateFlow()

    private val _equippedClickEffect = MutableStateFlow(prefs.getString(KEY_EQUIPPED_CLICK_EFFECT, "click_heart"))
    val equippedClickEffect: StateFlow<String?> = _equippedClickEffect.asStateFlow()

    init {
        // Initial snapshot
        syncWidget()
    }

    private fun loadEquippedPets(): Set<String> {
        val rawJson = prefs.getString(KEY_EQUIPPED_PETS_SET, null)
        if (rawJson != null) {
            val set = mutableSetOf<String>()
            try {
                val arr = JSONArray(rawJson)
                for (i in 0 until arr.length()) set.add(arr.getString(i))
            } catch (_: Exception) {}
            return set
        }
        val legacySingle = prefs.getString(KEY_EQUIPPED_PET, null)
        return if (legacySingle != null) setOf(legacySingle) else emptySet()
    }

    private fun saveEquippedPets(pets: Set<String>) {
        val arr = JSONArray()
        pets.forEach { arr.put(it) }
        prefs.edit()
            .putString(KEY_EQUIPPED_PETS_SET, arr.toString())
            .putString(KEY_EQUIPPED_PET, pets.firstOrNull())
            .apply()
        _equippedPets.value = pets
        _equippedPet.value = pets.firstOrNull()
    }

    private fun loadOwnedIds(): Set<String> {
        val raw = prefs.getString("owned_ids_json", null) ?: return emptySet()
        val set = mutableSetOf<String>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                set.add(arr.getString(i))
            }
        } catch (_: Exception) {}
        return set
    }

    private fun saveOwnedIds(ids: Set<String>) {
        val arr = JSONArray()
        ids.forEach { arr.put(it) }
        prefs.edit().putString("owned_ids_json", arr.toString()).apply()
        _ownedItemIds.value = ids
    }

    fun isOwned(itemId: String): Boolean =
        itemId == "wbg_black" || itemId == "wborder_default" || _ownedItemIds.value.contains(itemId)

    fun buyItem(item: ShopItem, wallet: PetWalletManager): Boolean {
        if (isOwned(item.id)) return true
        if (wallet.spendTokens(item.price)) {
            val updated = _ownedItemIds.value.toMutableSet()
            updated.add(item.id)
            saveOwnedIds(updated)
            equipItem(item)
            return true
        }
        return false
    }

    fun equipItem(item: ShopItem) {
        if (!isOwned(item.id)) return
        when (item.category) {
            ItemCategory.ACCESSORY -> {
                val current = _equippedAccessory.value
                val next = if (current == item.id) null else item.id
                _equippedAccessory.value = next
                prefs.edit().putString(KEY_EQUIPPED_ACCESSORY, next).apply()
            }
            ItemCategory.HEADWEAR -> {
                val current = _equippedHeadwear.value
                val next = if (current == item.id) null else item.id
                _equippedHeadwear.value = next
                prefs.edit().putString(KEY_EQUIPPED_HEADWEAR, next).apply()
            }
            ItemCategory.PET -> {
                val currentSet = _equippedPets.value.toMutableSet()
                if (currentSet.contains(item.id)) {
                    currentSet.remove(item.id)
                } else {
                    currentSet.add(item.id)
                }
                saveEquippedPets(currentSet)
            }
            ItemCategory.POSE -> {
                val current = _equippedPose.value
                val next = if (current == item.id) null else item.id
                _equippedPose.value = next
                prefs.edit().putString(KEY_EQUIPPED_POSE, next).apply()
            }
            ItemCategory.OUTFIT -> {
                val current = _equippedAccessory.value
                val next = if (current == item.id) null else item.id
                _equippedAccessory.value = next
                prefs.edit().putString(KEY_EQUIPPED_ACCESSORY, next).apply()
            }
            ItemCategory.FUR -> {
                val current = _equippedFur.value
                val next = if (current == item.id) "default" else item.id
                _equippedFur.value = next
                prefs.edit().putString(KEY_EQUIPPED_FUR, next).apply()
            }
            ItemCategory.LEGENDARY -> {
                val current = _equippedLegendary.value
                val next = if (current == item.id) null else item.id
                _equippedLegendary.value = next
                prefs.edit().putString(KEY_EQUIPPED_LEGENDARY, next).apply()
            }
            ItemCategory.WIDGET_BG -> {
                val current = _equippedWidgetBg.value
                val next = if (item.id == "wbg_black") {
                    "wbg_black"
                } else {
                    if (current == item.id) "wbg_black" else item.id
                }
                _equippedWidgetBg.value = next
                prefs.edit().putString(KEY_EQUIPPED_WIDGET_BG, next).apply()
            }
            ItemCategory.WIDGET_BORDER -> {
                val current = _equippedWidgetBorder.value
                val next = if (item.id == "wborder_default") {
                    "wborder_default"
                } else {
                    if (current == item.id) "wborder_default" else item.id
                }
                _equippedWidgetBorder.value = next
                prefs.edit().putString(KEY_EQUIPPED_WIDGET_BORDER, next).apply()
            }
            ItemCategory.CLICK_EFFECT -> {
                val current = _equippedClickEffect.value
                val next = if (current == item.id) "click_heart" else item.id
                _equippedClickEffect.value = next
                prefs.edit().putString(KEY_EQUIPPED_CLICK_EFFECT, next).apply()
            }
        }
        syncWidget()
    }

    fun setWidgetBorderThickness(thickness: Int, sync: Boolean = true) {
        val clamped = thickness.coerceIn(MIN_WIDGET_BORDER_THICKNESS, MAX_WIDGET_BORDER_THICKNESS)
        _widgetBorderThickness.value = clamped
        prefs.edit().putInt(KEY_WIDGET_BORDER_THICKNESS, clamped).apply()
        if (sync) {
            syncWidget()
        }
    }

    fun syncWidget() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FoxSnapshotHelper.updateSnapshot(context, this@PetShopManager)
                val intent = Intent("com.example.widget.FORCE_UPDATE")
                intent.`package` = context.packageName
                context.sendBroadcast(intent)
            } catch (_: Throwable) {
                // Ignore transient storage/teardown exceptions during background widget refresh
            }
        }
    }

    companion object {
        const val KEY_EQUIPPED_ACCESSORY = "equipped_accessory"
        const val KEY_EQUIPPED_HEADWEAR = "equipped_headwear"
        const val KEY_EQUIPPED_PET = "equipped_pet"
        const val KEY_EQUIPPED_PETS_SET = "equipped_pets_set"
        const val KEY_EQUIPPED_POSE = "equipped_pose"
        const val KEY_EQUIPPED_FUR = "equipped_fur"
        const val KEY_EQUIPPED_LEGENDARY = "equipped_legendary"
        const val KEY_EQUIPPED_WIDGET_BG = "equipped_widget_bg"
        const val KEY_EQUIPPED_WIDGET_BORDER = "equipped_widget_border"
        const val KEY_WIDGET_BORDER_THICKNESS = "widget_border_thickness"
        const val KEY_EQUIPPED_CLICK_EFFECT = "equipped_click_effect"

        const val MIN_WIDGET_BORDER_THICKNESS = 0
        const val MAX_WIDGET_BORDER_THICKNESS = 10
        const val DEFAULT_WIDGET_BORDER_THICKNESS = 3

        fun computeWidgetBorderRatio(thickness: Int): Float =
            thickness.coerceIn(MIN_WIDGET_BORDER_THICKNESS, MAX_WIDGET_BORDER_THICKNESS) * 0.006f

        fun getFurPrimaryArgb(furId: String): Int = when (furId) {
            "fur_snow" -> 0xFFE2E8F0.toInt()
            "fur_obsidian" -> 0xFF334155.toInt()
            "fur_gold" -> 0xFFF59E0B.toInt()
            "fur_pink" -> 0xFFF472B6.toInt()
            "fur_lavender" -> 0xFF8B5CF6.toInt()
            "fur_mint" -> 0xFF10B981.toInt()
            "fur_crimson" -> 0xFFDC2626.toInt()
            "fur_shadow" -> 0xFF312E81.toInt()
            "fur_matcha" -> 0xFF65A30D.toInt()
            "fur_rose_gold" -> 0xFFE1708F.toInt()
            "fur_galaxy" -> 0xFF1E1B4B.toInt()
            else -> 0xFFFF7700.toInt()
        }

        fun resolveWidgetBorderArgbColors(borderId: String, furId: String): IntArray = when (borderId) {
            "wborder_white" -> intArrayOf(0xFFF8FAFC.toInt())
            "wborder_black" -> intArrayOf(0xFF1F2937.toInt())
            "wborder_gold" -> intArrayOf(0xFFD97706.toInt(), 0xFFFDE047.toInt())
            "wborder_sakura" -> intArrayOf(0xFFF472B6.toInt())
            "wborder_mint" -> intArrayOf(0xFF10B981.toInt())
            "wborder_sky" -> intArrayOf(0xFF38BDF8.toInt())
            "wborder_lavender" -> intArrayOf(0xFFA855F7.toInt())
            "wborder_crimson" -> intArrayOf(0xFFEF4444.toInt())
            "wborder_neon" -> intArrayOf(0xFF06B6D4.toInt(), 0xFF38BDF8.toInt())
            "wborder_aurora" -> intArrayOf(0xFF38BDF8.toInt(), 0xFFA855F7.toInt(), 0xFFEC4899.toInt())
            else -> intArrayOf(getFurPrimaryArgb(furId))
        }

        @StringRes
        fun getItemNameRes(itemId: String): Int = when (itemId) {
            // Accessories
            "bowtie" -> R.string.shop_item_bowtie
            "scarf" -> R.string.shop_item_scarf
            "bell" -> R.string.shop_item_bell
            "backpack" -> R.string.shop_item_backpack
            "lantern_charm" -> R.string.shop_item_lantern_charm
            "cape_starlight" -> R.string.shop_item_cape_starlight
            // Headwear
            "flower" -> R.string.shop_item_flower
            "wizard_hat" -> R.string.shop_item_wizard_hat
            "sunglasses" -> R.string.shop_item_sunglasses
            "crown" -> R.string.shop_item_crown
            "party_hat" -> R.string.shop_item_party_hat
            "beret" -> R.string.shop_item_beret
            "angel_bow" -> R.string.shop_item_angel_bow
            "fox_mask" -> R.string.shop_item_fox_mask
            "headphones" -> R.string.shop_item_headphones
            "chef_hat" -> R.string.shop_item_chef_hat
            // Pets
            "pet_bluebird" -> R.string.shop_item_pet_bluebird
            "pet_slime" -> R.string.shop_item_pet_slime
            "pet_ghost" -> R.string.shop_item_pet_ghost
            "pet_bat" -> R.string.shop_item_pet_bat
            "pet_fairy" -> R.string.shop_item_pet_fairy
            "pet_cat_angel" -> R.string.shop_item_pet_cat_angel
            "pet_dragon" -> R.string.shop_item_pet_dragon
            "pet_shiba_cloud" -> R.string.shop_item_pet_shiba_cloud
            "pet_ufo" -> R.string.shop_item_pet_ufo
            "pet_phoenix" -> R.string.shop_item_pet_phoenix
            "pet_moon_rabbit" -> R.string.shop_item_pet_moon_rabbit
            "pet_owl" -> R.string.shop_item_pet_owl
            "pet_koi_lantern" -> R.string.shop_item_pet_koi_lantern
            "pet_sakura_butterfly" -> R.string.shop_item_pet_sakura_butterfly
            "pet_astronaut_duck" -> R.string.shop_item_pet_astronaut_duck
            "pet_kitsune_spirit" -> R.string.shop_item_pet_kitsune_spirit
            "pet_celestial_whale" -> R.string.shop_item_pet_celestial_whale
            // Poses
            "pose_sit_wave" -> R.string.shop_item_pose_sit_wave
            "pose_loaf" -> R.string.shop_item_pose_loaf
            "pose_deepsleep" -> R.string.shop_item_pose_deepsleep
            "pose_stretch" -> R.string.shop_item_pose_stretch
            "pose_pillow" -> R.string.shop_item_pose_pillow
            "pose_belly_rub" -> R.string.shop_item_pose_belly_rub
            "pose_tea_time" -> R.string.shop_item_pose_tea_time
            "pose_meditate" -> R.string.shop_item_pose_meditate
            "pose_book_study" -> R.string.shop_item_pose_book_study
            "pose_dive_snow" -> R.string.shop_item_pose_dive_snow
            "pose_picnic_bento" -> R.string.shop_item_pose_picnic_bento
            "pose_kotatsu" -> R.string.shop_item_pose_kotatsu
            "pose_stargaze" -> R.string.shop_item_pose_stargaze
            "pose_guitar" -> R.string.shop_item_pose_guitar
            "pose_onsen" -> R.string.shop_item_pose_onsen
            "pose_gaming" -> R.string.shop_item_pose_gaming
            // Outfits
            "detective" -> R.string.shop_item_detective
            "peter_pan" -> R.string.shop_item_peter_pan
            "king_robe" -> R.string.shop_item_king_robe
            "kimono" -> R.string.shop_item_kimono
            "shrine_miko" -> R.string.shop_item_shrine_miko
            "astronaut" -> R.string.shop_item_astronaut
            "samurai" -> R.string.shop_item_samurai
            "phantom_thief" -> R.string.shop_item_phantom_thief
            // Fur
            "fur_snow" -> R.string.shop_item_fur_snow
            "fur_gold" -> R.string.shop_item_fur_gold
            "fur_obsidian" -> R.string.shop_item_fur_obsidian
            "fur_lavender" -> R.string.shop_item_fur_lavender
            "fur_mint" -> R.string.shop_item_fur_mint
            "fur_crimson" -> R.string.shop_item_fur_crimson
            "fur_pink" -> R.string.shop_item_fur_pink
            "fur_matcha" -> R.string.shop_item_fur_matcha
            "fur_shadow" -> R.string.shop_item_fur_shadow
            "fur_rose_gold" -> R.string.shop_item_fur_rose_gold
            "fur_galaxy" -> R.string.shop_item_fur_galaxy
            // Legendary
            "wings" -> R.string.shop_item_wings
            "sakura_bloom" -> R.string.shop_item_sakura_bloom
            "halo" -> R.string.shop_item_halo
            "cyber_matrix" -> R.string.shop_item_cyber_matrix
            "dragon_aura" -> R.string.shop_item_dragon_aura
            "phoenix_wings" -> R.string.shop_item_phoenix_wings
            "abyssal_crown" -> R.string.shop_item_abyssal_crown
            "starfall_orbit" -> R.string.shop_item_starfall_orbit
            "kitsune_nine_tails" -> R.string.shop_item_kitsune_nine_tails
            // Widget BG
            "wbg_black" -> R.string.shop_item_wbg_black
            "wbg_starry" -> R.string.shop_item_wbg_starry
            "wbg_forest" -> R.string.shop_item_wbg_forest
            "wbg_cloud" -> R.string.shop_item_wbg_cloud
            "wbg_cyber" -> R.string.shop_item_wbg_cyber
            "wbg_sunset" -> R.string.shop_item_wbg_sunset
            "wbg_matrix_rain" -> R.string.shop_item_wbg_matrix_rain
            "wbg_sakura_garden" -> R.string.shop_item_wbg_sakura_garden
            "wbg_underwater" -> R.string.shop_item_wbg_underwater
            "wbg_volcano" -> R.string.shop_item_wbg_volcano
            // Widget Border
            "wborder_default" -> R.string.shop_item_wborder_default
            "wborder_white" -> R.string.shop_item_wborder_white
            "wborder_black" -> R.string.shop_item_wborder_black
            "wborder_gold" -> R.string.shop_item_wborder_gold
            "wborder_sakura" -> R.string.shop_item_wborder_sakura
            "wborder_mint" -> R.string.shop_item_wborder_mint
            "wborder_sky" -> R.string.shop_item_wborder_sky
            "wborder_lavender" -> R.string.shop_item_wborder_lavender
            "wborder_crimson" -> R.string.shop_item_wborder_crimson
            "wborder_neon" -> R.string.shop_item_wborder_neon
            "wborder_aurora" -> R.string.shop_item_wborder_aurora
            // Click Effects
            "click_heart" -> R.string.shop_item_click_heart
            "click_star" -> R.string.shop_item_click_star
            "click_spark" -> R.string.shop_item_click_spark
            "click_bubble" -> R.string.shop_item_click_bubble
            "click_lightning" -> R.string.shop_item_click_lightning
            else -> 0
        }
    }
}
