Batch Rename 為 AutoJs6 提供批次重新命名: 以尋找與取代, 規則運算式, 計數器, 日期變數, 相片元數據與漢字轉拼音一次重新命名多個文件和文件夾. 執行前可逐項預覽, 執行後可以撤銷. 插件沒有桌面圖標, 在 AutoJs6 的文件管理器或腳本中使用.

### 開始使用

1. 確認 AutoJs6 插件中心裏本插件已啟用.
2. 在 AutoJs6 文件管理器中長按進入多選, 選中要重新命名的文件或文件夾, 點選擇欄中的 "批次重新命名".
3. 在 "尋找" 與 "取代為" 中輸入內容, 預覽會即時列出每一項的原名與新名; 取消勾選可排除項目.
4. 確認無誤後點 "重新命名". 結果不符合預期時, 點頂欄的 "復原上一批" 恢復原名.

### 主要功能

- **入口**: 還可以在文件夾菜單中選擇 "批次重新命名其中的項目", 或在重新命名對話框的菜單中選擇 "批次重新命名...".
- **尋找與取代**: 純文字或 "規則運算式", 可選 "區分大小寫" 與 "全部比對"; "套用範圍" 可選 "僅名稱", "僅副檔名" 或 "名稱與副檔名".
- **取代變數**: 在 "範圍與格式" 中啟用 "計數器", "日期時間變數" 或 "隨機字串" 後, "取代為" 可使用 `${start=1;padding=3}`, `$YYYY` 等變數.
- **漢字轉拼音**: "名稱清理" 中的 "漢字轉拼音" 把新名稱中的漢字轉為拼音, 可選聲調, 分隔符與只取首字母; 變數 `${pinyin}` 插入原名的拼音.
- **相片元數據**: 開啟 "元數據變數" 後可用拍攝時間, 相機, 光圈, GPS 等資訊為相片命名, 例如 `$DATE_TAKEN_YYYY`; 缺少元數據的項目會標出.
- **名稱整理**: "文字格式" 轉換大小寫; "名稱清理" 中還有 "全形轉半形", "取代不允許的字元", "去除首尾空格" 與 "接續現有名稱的編號" 等.
- **衝突處理**: "新名稱被佔用時" 可選 "存在衝突時不重新命名", "略過衝突的項目", "加上編號" 或 "取代現有項目"; 被取代的項目移入 AutoJs6 回收站.
- **命名預設**: 頂欄的 "預設" 菜單可載入預設, 也可選擇 "將目前選項儲存為預設..." 或 "管理預設..." 重新命名, 刪除與匯入匯出預設.
- **撤銷與歷史**: "更多選項" 菜單中的 "重命名歷史" 打開 AutoJs6 的歷史頁面, 可查看, 撤銷或刪除以往的批次.

### 在腳本中使用

腳本中通過 `files.batchRename` 使用. `plan` 只計算方案而不修改文件, 檢查後再交給 `apply` 執行:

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

`files.batchRename(paths, options)` 相當於先 `plan` 再 `apply`, 返回的結果可以交給 `undo` 撤銷:

```js
let result = files.batchRename('./notes', { search: 'draft', replace: 'final' });
let undone = files.batchRename.undo(result);
console.log(undone.state, undone.counts.restored);
```

- 選項 `preset` 引用插件中保存的命名預設, 給出的其他選項在預設之上疊加.
- `replace` 中 `$` 後緊跟字母時會被識別為日期變數, 需要字面 `$` 時寫作 `$$`, 或設置 `dateTime: false`.
- 插件未啟用或版本不兼容時調用會拋出錯誤, 可以先用 `files.batchRename.isAvailable()` 檢查.
- Bun 中透過 `host.files.batchRename` 使用, 需先在 Bun Runtime 插件的設定頁開啟 `batchrename.control`.

### 運行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 插件不需要存儲權限: 它只計算新名稱, 重新命名, 衝突檢查與撤銷記錄都由 AutoJs6 完成.

### 常見問題

**部分項目沒有重新命名的原因**

新名稱與其他項目重複, 已被佔用, 為空或含有存儲不允許的字符時, 該項目不會重新命名, 預覽中會標出原因. 列出之後又被修改的文件也會略過, 以免覆蓋新的改動.

**撤銷沒有恢復全部項目的原因**

重新命名之後又被修改, 移動或刪除的項目不會恢復. 每個來源默認只保留最近 20 批, 更早的批次無法撤銷; 可在 "重命名歷史" 頁面菜單的 "每個來源保留的批數" 中改為 50 或 100.

**桌面上沒有插件圖標的原因**

插件沒有獨立入口, 由 AutoJs6 自動發現, 全部操作都在 AutoJs6 的文件管理器或腳本中進行.

完整的選項, 變數與返回值見 [AutoJs6 文檔 > 批量重命名](https://supermonster003.github.io/AutoJs6-Documentation/#/files?id=m-batchrename), 其他資訊見 [項目主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-Batch-Rename).
