Batch Rename 为 AutoJs6 提供批量重命名: 用查找替换, 正则表达式, 计数器, 日期变量, 照片元数据与汉字转拼音一次重命名多个文件和文件夹. 执行前可逐项预览, 执行后可以撤销. 插件没有桌面图标, 在 AutoJs6 的文件管理器或脚本中使用.

### 开始使用

1. 确认 AutoJs6 插件中心里本插件已启用.
2. 在 AutoJs6 文件管理器中长按进入多选, 选中要改名的文件或文件夹, 点选择栏中的 "批量重命名".
3. 在 "查找" 与 "替换为" 中输入内容, 预览会即时列出每一项的原名与新名; 取消勾选可排除条目.
4. 确认无误后点 "重命名". 结果不符合预期时, 点顶栏的 "撤销上一批" 恢复原名.

### 主要功能

- **入口**: 还可以在文件夹菜单中选择 "批量重命名其中的项目", 或在重命名对话框的菜单中选择 "批量重命名...".
- **查找与替换**: 纯文本或 "正则表达式", 可选 "区分大小写" 与 "全部匹配"; "作用范围" 可选 "仅名称", "仅扩展名" 或 "名称与扩展名".
- **替换变量**: 在 "范围与格式" 中启用 "计数器", "日期时间变量" 或 "随机字符串" 后, "替换为" 可使用 `${start=1;padding=3}`, `$YYYY` 等变量.
- **汉字转拼音**: "名称清理" 中的 "汉字转拼音" 把新名称中的汉字转为拼音, 可选声调, 分隔符与只取首字母; 变量 `${pinyin}` 插入原名的拼音.
- **照片元数据**: 开启 "元数据变量" 后可用拍摄时间, 相机, 光圈, GPS 等信息为照片命名, 例如 `$DATE_TAKEN_YYYY`; 缺少元数据的条目会标出.
- **名称整理**: "文本格式" 转换大小写; "名称清理" 中还有 "全角转半角", "替换不允许的字符", "去除首尾空格" 与 "接续既有名称的编号" 等.
- **冲突处理**: "新名称被占用时" 可选 "存在冲突时不重命名", "跳过冲突的条目", "添加编号" 或 "替换既有条目"; 被替换的条目移入 AutoJs6 回收站.
- **命名预设**: 顶栏的 "预设" 菜单可载入预设, 也可选择 "将当前选项保存为预设..." 或 "管理预设..." 重命名, 删除与导入导出预设.
- **撤销与历史**: "更多选项" 菜单中的 "重命名历史" 打开 AutoJs6 的历史页面, 可查看, 撤销或删除以往的批次.

### 在脚本中使用

脚本中通过 `files.batchRename` 使用. `plan` 只计算方案而不修改文件, 检查后再交给 `apply` 执行:

```js
let plan = files.batchRename.plan('./camera', {
    search: /^IMG_\d+/,
    replace: '$YYYY-$MM-$DD_${start=1;padding=3}',
    enumerate: true,
    includeFolders: false,
});
plan.items.filter(it => it.status === 'rename').forEach(it => console.log(it.name, '->', it.newName));
if (!plan.rejected) {
    let result = files.batchRename.apply(plan);
    console.log(result.counts.renamed);
}
```

`files.batchRename(paths, options)` 相当于先 `plan` 再 `apply`, 返回的结果可以交给 `undo` 撤销:

```js
let result = files.batchRename('./notes', { search: 'draft', replace: 'final' });
let undone = files.batchRename.undo(result);
console.log(undone.state, undone.counts.restored);
```

- 选项 `preset` 引用插件中保存的命名预设, 给出的其他选项在预设之上叠加.
- `replace` 中 `$` 后紧跟字母时会被识别为日期变量, 需要字面 `$` 时写作 `$$`, 或设置 `dateTime: false`.
- 插件未启用或版本不兼容时调用会抛出错误, 可以先用 `files.batchRename.isAvailable()` 检查.
- Bun 中通过 `host.files.batchRename` 使用, 需先在 Bun Runtime 插件的设置页开启 `batchrename.control`.

### 运行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 插件不需要存储权限: 它只计算新名称, 改名, 冲突检查与撤销记录都由 AutoJs6 完成.

### 常见问题

**部分条目没有改名的原因**

新名称与其他条目重复, 已被占用, 为空或含有存储不允许的字符时, 该条目不会改名, 预览中会标出原因. 列出之后又被修改的文件也会跳过, 以免覆盖新的改动.

**撤销没有恢复全部条目的原因**

改名之后又被修改, 移动或删除的条目不会恢复. 每个来源默认只保留最近 20 批, 更早的批次无法撤销; 可在 "重命名历史" 页面菜单的 "每个来源保留的批数" 中改为 50 或 100.

**桌面上没有插件图标的原因**

插件没有独立入口, 由 AutoJs6 自动发现, 全部操作都在 AutoJs6 的文件管理器或脚本中进行.

完整的选项, 变量与返回值见 [AutoJs6 文档 > 批量重命名](https://supermonster003.github.io/AutoJs6-Documentation/#/files?id=m-batchrename), 其他信息见 [项目主页](https://github.com/SuperMonster003/AutoJs6-Plugin-Batch-Rename).
