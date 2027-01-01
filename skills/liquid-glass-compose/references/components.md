# 控件选型

`io.github.ershisiqiaomingyue.liquidglass.components` 提供控件，`io.github.ershisiqiaomingyue.liquidglass.core` 提供主题、材质、尺寸和 `GlassIcons`。需要整页示例时见 [GlassPreferences.kt](../assets/GlassPreferences.kt)。

## 按交互选择

| 需求 | 组件与关键参数 |
| --- | --- |
| 内容卡片、徽标 | `GlassCard` 的内容为 `ColumnScope`，默认 `GlassSurface.Frosted`。`GlassBadge(text = …)` 可用 `shimmer = false` 关闭流光。 |
| 单个状态标签 | 常驻标签用 `GlassTag("使用中", tone = GlassTagTone.Success, showDot = true)`，无点击行为，无流光，尺寸用 `GlassBadgeSize`。可选 `Neutral / Accent / Success / Warning / Danger`。左侧优先级为 `leadingContent`、`leadingIcon`、圆点，右侧使用 `trailingContent`。 |
| 操作按钮 | `GlassButton(onClick = …, text = …)`。主按钮可设 `material = GlassMaterial.Tinted`。仅图标用 `GlassIconButton` 并提供 `contentDescription`。标题和工具栏可设 `framed = false` 隐去常驻外框，仍保留按压反馈，关闭按钮默认有框。同组操作用 `GlassButtonGroup` 与 `GlassButtonGroupItem`。 |
| 异步或滑动操作 | `GlassActionButton` 传 `GlassActionState`，`GlassSlideToConfirm` 传 `GlassSlideState`，由业务结果驱动 `Idle / Pending / Success`。 |
| 文本、搜索 | `GlassInput(value, onValueChange)` 提供 `errorText`、`keyboardOptions` 和 `visualTransformation`。`GlassSearch(query, onQueryChange)` 由调用方传入过滤后的 `results` 和 `onResultClick`。 用 `LocalGlassFieldStyle` 单独配置光标和聚焦边线。多行编辑器可在玻璃材质后调用 `glassFieldFocus`。 |
| 单选下拉框 | `GlassSelect(options, selectedValue, onValueChange)` 用 `GlassSelectOption.value` 回传稳定键。设置列表建议用 `size = GlassSize.Md`，选项最小高度 40 dp。默认 Lg 为 48 dp，多行内容会撑高。`search` 是内置搜索的占位文字，默认 `null`。`optionContent` 可定制行。 |
| 开关、勾选、数值、时间 | `GlassSwitch` 和 `GlassCheckbox` 用 `checked / onCheckedChange`。`GlassSlider` 使用 Float 和 `valueRange`。`GlassDateReel(hours, minutes, onTimeChange)` 选择时分。 |
| 页内切换 | `GlassTabs(options = …)` 放字符串。带图标、徽标用 `items = List<GlassTabItem>`。两者都用 `selectedIndex / onSelectedIndexChange`。 |
| 页面导航、折叠列表 | `GlassTabBar` 接收 `GlassTabBarItem(id, label, icon)` 列表。用作菜单的入口指定 `isAction = true`，保留按钮语义。再次点击当前项走 `onReselect`，切换项走 `onSelectedIndexChange`。`GlassAccordion` 用 `expandedId / onExpandedChange` 控制展开项。 |
| 操作菜单 | `GlassOptionsMenu` 自带触发按钮。自定义锚点时把触发器和 `GlassDropdownMenu` 或原位展开的 `GlassMenu` 放在同一个贴合触发器大小的 `Box` 中。菜单接收 `GlassMenuItem` 列表。混合菜单可用 `GlassDropdownMenu` 的 `content` 插槽，内含 `LazyColumn` 时传 `scrollable = false`。在 Android 上通过 `properties` 保留敏感窗口策略。 |
| 自定义菜单行 | 内置菜单已有触摸、悬停和聚焦反馈。自定义行在 `clickable` 或 `selectable` 之前使用 `glassMenuFeedback(source, shape = …)`。`shape` 只控制高亮范围，可给分割线留出间距。共享同一个 `MutableInteractionSource`，点击指示设为 `null`，两处使用相同的 `enabled`。 |
| 自定义浮层 | `GlassPopover(expanded, onDismissRequest)` 的内容可放 `GlassPopoverAction`。点击自定义操作后自行更新展开状态。 |
| 模态表单 | `GlassDialog(visible, onDismissRequest, title)` 的内容可用 `GlassDialogTextField`。右上角关闭按钮放进 `titleTrailing`，用 `properties` 传递已有的 `DialogProperties`。在 `actions` 中给 `GlassDialogButton` 设置同等 `weight`，按钮支持带前景色的内容插槽。 |

## 尺寸与图标

- `GlassSize.Sm / Md / Lg / Xl` 的标称高度为 32、40、48、64 dp。分段标签和消息会按内容调整。开关、勾选框、徽标各有 `GlassSwitchSize`、`GlassCheckboxSize`、`GlassBadgeSize`。
- 输入、搜索、选择器的同侧插槽优先级为 `leadingContent / trailingContent`、`leadingIcon / trailingIcon`、组件默认图标。`GlassSelect` 另有展开箭头。自定义清空操作时给输入框设 `clearable = false`，避免重复按钮。
- `GlassButton.content` 替换整行。只调整图标位置用 `iconPosition = GlassIconPosition.End`。`GlassIconButton` 的自定义插槽叫 `iconContent`。
- 图标族默认为 `GlassIconStyle.Round`，另有 `Duo`。子树用 `GlassIconTheme` 设置 `style`，如需覆盖默认搜索图标，传 `defaults = GlassTheme.icons.copy(search = GlassIcons.Filter)`。内置图标按明暗和按钮表面配色，应用强调色和 `tint` 不会改色。品牌图案使用外部 `ImageVector` 或插槽。
- 动效按钮点击时自动播放。单个 `GlassIcon` 改变非空 `animationKey` 可重播，禁用自动点击动效用 `GlassIconTheme(animateClicks = false)`。加载时使用 `GlassLoader(running = busy)`。图标名称以当前版本 `GlassIcons` 的属性为准，源码仓库可打开 `docs/icons.html` 预览。

## 示例

用稳定值保存选择，显示文案可随语言切换。下例同时演示了默认图标替换和搜索下拉框。

```kotlin
import androidx.compose.runtime.Composable
import io.github.ershisiqiaomingyue.liquidglass.components.*
import io.github.ershisiqiaomingyue.liquidglass.core.*

@Composable
fun GlassRegionPicker(regions: List<GlassSelectOption>, regionId: String?, onPick: (String) -> Unit) {
    GlassIconTheme(defaults = GlassTheme.icons.copy(search = GlassIcons.Filter)) {
        GlassSelect(
            options = regions,
            selectedValue = regionId,
            onValueChange = onPick,
            placeholder = "选择地区",
            search = "搜索地区",
            empty = "没有匹配的地区",
            leadingIcon = GlassIcons.Globe,
        )
    }
}
```
