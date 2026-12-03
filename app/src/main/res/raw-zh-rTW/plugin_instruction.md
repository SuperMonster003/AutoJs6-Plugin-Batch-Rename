Batch Rename 為 AutoJs6 提供批次重新命名: 以尋找與取代, 規則運算式, 計數器, 日期變數, 相片中繼資料與漢字轉拼音一次重新命名多個檔案和資料夾. 執行前可逐項預覽, 執行後可以撤銷. 外掛沒有桌面圖示, 在 AutoJs6 的檔案管理器或指令碼中使用.

### 開始使用

1. 確認 AutoJs6 外掛中心裡本外掛已啟用.
2. 在 AutoJs6 檔案管理器中長按進入多選, 選取要重新命名的檔案或資料夾, 點選取列中的 "批次重新命名".
3. 在 "尋找" 與 "取代為" 中輸入內容, 預覽會即時列出每一項的原名與新名; 取消勾選可排除項目.
4. 確認無誤後點 "重新命名". 結果不符合預期時, 點頂端列的 "復原上一批" 恢復原名.

### 主要功能

- **入口**: 也可以在資料夾選單中選擇 "批次重新命名其中的項目", 或在重新命名對話方塊的選單中選擇 "批次重新命名...".
- **尋找與取代**: 純文字或 "規則運算式", 可選 "區分大小寫" 與 "全部比對"; "套用範圍" 可選 "僅名稱", "僅副檔名" 或 "名稱與副檔名".
- **取代變數**: 在 "範圍與格式" 中啟用 "計數器", "日期時間變數" 或 "隨機字串" 後, "取代為" 可使用 `${start=1;padding=3}`, `$YYYY` 等變數.
- **漢字轉拼音**: "名稱清理" 中的 "漢字轉拼音" 把新名稱中的漢字轉為拼音, 可選聲調, 分隔符號與只取首字母; 變數 `${pinyin}` 插入原名的拼音.
- **相片中繼資料**: 開啟 "中繼資料變數" 後可用拍攝時間, 相機, 光圈, GPS 等資訊為相片命名, 例如 `$DATE_TAKEN_YYYY`; 缺少中繼資料的項目會標出.
- **名稱整理**: "文字格式" 轉換大小寫; "名稱清理" 中還有 "全形轉半形", "取代不允許的字元", "去除首尾空格" 與 "接續現有名稱的編號" 等.
- **衝突處理**: "新名稱被佔用時" 可選 "存在衝突時不重新命名", "略過衝突的項目", "加上編號" 或 "取代現有項目"; 被取代的項目移入 AutoJs6 回收站.
- **命名預設**: 頂端列的 "預設" 選單可載入預設, 也可選擇 "將目前選項儲存為預設..." 或 "管理預設..." 重新命名, 刪除與匯入匯出預設.
- **撤銷與記錄**: "更多選項" 選單中的 "重新命名記錄" 開啟 AutoJs6 的記錄頁面, 可檢視, 撤銷或刪除以往的批次.

### 在指令碼中使用

指令碼中透過 `files.batchRename` 使用. `plan` 只計算方案而不修改檔案, 檢查後再交給 `apply` 執行:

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

`files.batchRename(paths, options)` 相當於先 `plan` 再 `apply`, 傳回的結果可以交給 `undo` 撤銷:

```js
let result = files.batchRename('./notes', { search: 'draft', replace: 'final' });
let undone = files.batchRename.undo(result);
console.log(undone.state, undone.counts.restored);
```

- 選項 `preset` 參照外掛中儲存的命名預設, 指定的其他選項在預設之上疊加.
- `replace` 中 `$` 後緊跟字母時會被識別為日期變數, 需要字面 `$` 時寫作 `$$`, 或設定 `dateTime: false`.
- 外掛未啟用或版本不相容時呼叫會拋出錯誤, 可以先用 `files.batchRename.isAvailable()` 檢查.
- Bun 中透過 `host.files.batchRename` 使用, 需先在 Bun Runtime 外掛的設定頁開啟 `batchrename.control`.

### 執行需求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 外掛不需要儲存空間權限: 它只計算新名稱, 重新命名, 衝突檢查與撤銷記錄都由 AutoJs6 完成.

### 常見問題

**部分項目沒有重新命名的原因**

新名稱與其他項目重複, 已被佔用, 為空或含有儲存空間不允許的字元時, 該項目不會重新命名, 預覽中會標出原因. 列出之後又被修改的檔案也會略過, 以免覆蓋新的變更.

**撤銷沒有還原全部項目的原因**

重新命名之後又被修改, 移動或刪除的項目不會還原. 每個來源預設只保留最近 20 批, 更早的批次無法撤銷; 可在 "重新命名記錄" 頁面選單的 "每個來源保留的批次數" 中改為 50 或 100.

**桌面上沒有外掛圖示的原因**

外掛沒有獨立入口, 由 AutoJs6 自動發現, 全部操作都在 AutoJs6 的檔案管理器或指令碼中進行.

完整的選項, 變數與傳回值見 [AutoJs6 文件 > 批次重新命名](https://supermonster003.github.io/AutoJs6-Documentation/#/files?id=m-batchrename), 其他資訊見 [專案主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-Batch-Rename).
