# 名称索引

按姓名首字母分组的列表。右侧 A–Z 和 `#` 可以按住滑动，列表会跳到对应分组，屏幕中间显示当前字母。搜索框按姓名或拼音前缀过滤。

## 运行界面

Android 17（API 37）模拟器上的实际界面。`image/0.jpg` 是 2014 年 Eclipse 版本的旧图。

分组列表：

![分组列表](image/list.png)

按住右侧字母，定位到 J，并显示字母气泡：

![字母索引](image/index.png)

输入拼音 `zhang`，只留下「张伟」和「张学友」：

![拼音搜索](image/search.png)

## 兼容范围

版本分布来自 Android Studio 在 2026 年 10 月统计的 Play 商店 7 日活跃设备（[heise 对这份数据的整理](https://www.heise.de/en/news/Android-version-distribution-in-October-2026-Android-16-leads-11504842.html)，与 [composables.com](https://composables.com/android-distribution-chart) 的同期表一致）。

| Android | API | 占有率 | 累计可覆盖（选作 minSdk 时） |
| --- | --- | --- | --- |
| 17 | 37 | 0.9% | 0.9% |
| 16 | 36 | 25.4% | 26.4% |
| 15 | 35 | 14.7% | 41.1% |
| 14 | 34 | 15.3% | 56.4% |
| 13 | 33 | 11.8% | 68.2% |
| 12 | 31 | 9.6% | 77.8% |
| 11 | 30 | 10.5% | 88.3% |
| 10 | 29 | 5.7% | 94.0% |
| 9 | 28 | 3.1% | 97.1% |
| 8.1 | 27 | 1.5% | 98.6% |
| 8.0 | 26 | 0.5% | 99.1% |
| 7.1 及更早 | ≤25 | 合计约 0.9% | — |

主流原生机型是 Android 8 到 Android 17。Android 7 及更早的每个版本都不到 0.3%，不再算主流。因此：

- `minSdk` 26（Android 8.0），覆盖约 99.1% 的活跃设备，并使用自适应图标。
- `compileSdk` / `targetSdk` 36（Android 16）。16 是当前占有率最高的版本；target 36 的应用可以安装到 Android 17。
- 界面从 Android 15 起默认边到边，用 `enableEdgeToEdge()` 处理状态栏、导航栏、刘海和输入法，避免列表被系统栏挡住。
- 字母条的字号按可用高度计算，不再使用原来写死的 20px。

本次在 Android 17 模拟器（1080×2424，420dpi）上安装运行，确认分组、索引跳转、字母气泡、拼音过滤和点击名称的提示都正常。`./gradlew :app:testDebugUnitTest` 用原拼音结果做了对照。

## 架构

只有一个界面、一份本地名单，所以没有拆成多个 Gradle 模块。分层放在 `app` 里，依赖方向固定：界面可以调用领域和数据，领域不引用 Android，也不引用数据层。

```mermaid
flowchart TB
    subgraph ui [界面]
        Activity[MainActivity]
        Screen[NameIndexScreen]
        Rail[IndexRail]
        Vm[NameIndexViewModel]
    end
    subgraph domain [领域]
        Directory[ContactDirectory]
        Model[Contact]
    end
    subgraph data [数据]
        Catalog[ContactCatalog]
        Pinyin[Gb2312Pinyin]
    end
    Activity --> Screen
    Screen --> Rail
    Screen --> Vm
    Vm --> Directory
    Vm --> Catalog
    Vm --> Pinyin
    Directory --> Model
```

| 包 | 职责 |
| --- | --- |
| `domain` | `Contact`、分组字母、稳定排序、过滤。纯 Kotlin。 |
| `data` | 原来的姓名列表，以及从 `CharacterParser` 原样迁过来的 GB2312 拼音表。 |
| `ui` | Compose 界面、字母条手势、`ViewModel` 里的查询状态。 |
| `MainActivity` | 边到边和 Compose 入口。 |

拼音实现留在数据层，是因为领域层只需要一个 `(String) -> String`。同一套排序和过滤可以换别的拼音算法，不用改界面。

查询状态放在 `NameIndexViewModel`，用 `mutableStateOf` 保存关键字，用 `derivedStateOf` 得到当前列表。旋转屏幕后 ViewModel 还在，关键字不会丢。字母条按下时的气泡是手势过程中的临时状态，留在界面里。

## 行为

名单和原来 `arrays.xml` 的顺序一致。

- 取整段拼音的首字符作为分组。A–Z 按字母排，`#`、`$`、`~` 这类开头进 `#`，并且 `#` 在最后。
- 同一字母里保持原来名单中的先后，所以 J 下面仍是 Jobs，然后才是 Jack。
- 关键字为空时显示全部。否则姓名包含关键字，或拼音以前缀匹配，忽略大小写。`zhang` 命中张伟、张学友。
- 按住右侧字母时，有对应分组就滚到该分组标题，并显示绿色字母气泡；松开后气泡消失，列表留在该位置。没有数据的字母只显示气泡，不滚动。
- 点一条名称，用 Toast 显示这个名字。
- 搜索关键字变化时，列表回到顶部，避免还停在旧的滚动位置。

拼音表和 2014 年的 `CharacterParser` 使用同一套 GB2312 边界值。表里没有的字仍变成 `?`，所以「陶喆」的拼音还是 `tao?`，分组仍是 T。单测把 43 个姓名的拼音和原 Java 程序的输出逐条对过。

## 目录

```
app/src/main/java/com/example/nameindexbar/
├── MainActivity.kt
├── data/
│   ├── ContactCatalog.kt
│   ├── Gb2312Pinyin.kt
│   └── Gb2312PinyinTable.kt
├── domain/
│   ├── Contact.kt
│   └── ContactDirectory.kt
└── ui/
    ├── IndexRail.kt
    ├── NameIndexScreen.kt
    ├── NameIndexViewModel.kt
    └── theme/NameIndexTheme.kt
```

## 构建

需要 JDK 17 或 21，以及 Android SDK 36。在 `local.properties` 里写上本机 SDK 路径：

```
sdk.dir=/path/to/Android/sdk
```

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

调试包在 `app/build/outputs/apk/debug/app-debug.apk`。
