<img src="docs/FoldIME.svg" width="88" alt="FoldIME">

# FoldIME · 0.4.0-beta.1

[English](README.md) · [APKをダウンロード](https://github.com/pinshooo/FoldIME/releases/download/v0.4.0-beta.1/FoldIME-v0.4.0-beta.1-release.apk) · [リリースノート](https://github.com/pinshooo/FoldIME/releases/tag/v0.4.0-beta.1) · [OriginSplit](https://github.com/pinshooo/OriginSplit)

FoldIMEは、折りたたみスマートフォンの開閉に合わせてAndroidのキーボードを自動で切り替えます。たとえば、内画面ではGboard、外画面ではSimejiを使えます。キーボードは端末で有効にしたものから選べます。

**root・Shizukuは不要です。初回のみPCからADBで権限を付与します。**

## 対応状況

| 対象 | 確認した範囲 |
| --- | --- |
| vivo X Fold6（中国版OriginOS 7） | 開発版で実機確認済み。開閉両方向の切替、ロック解除後の動作、バックグラウンド監視を確認 |
| その他の折りたたみ端末・グローバル版 | 実機未検証。Android 11以上で、内外の物理解像度が異なることが必要 |
| 非給電時の長時間動作・消費電力 | 継続検証中。消灯30分の試験はUSB給電中に実施 |

非公式のベータ版です。今回の公開版は動作確認した0.4.0と同じアプリコードを使用しています。公開専用鍵で署名したAPK自体は検証端末にインストールしていません。

## スクリーンショット

<img src="docs/screenshots/inner.png" width="59%" alt="内画面でキーボードと設定を左右に配置"> <img src="docs/screenshots/outer.png" width="28%" alt="外画面でカードを縦に配置">

X Fold6で撮影した0.4.0の画面です。分割画面を含め、利用できる横幅に応じて1列と2列を切り替えます。日本語・英語に対応しています。

## 主な機能

- 開いたとき・閉じたときの画面とキーボードを個別に登録し、手動で切替をテストできます。
- フォアグラウンドサービスが画面の変化を受け取り、表示が落ち着いてから物理解像度を照合します。常時ポーリングは行いません。縦横回転は区別せず、消灯中や未登録の画面では書き込みません。ヒンジ角度は測定しません。
- 監視状態、権限、端末内の診断ログを確認できます。最近のアプリ一覧には表示されないため、アイコンか監視通知から開いてください。

## インストール前の注意

**開発版を使用している場合**、公開版とは署名が異なるため上書きできません。現在のキーボードの組み合わせを控え、自動切替をOFFにしてから、端末の設定で普段使うキーボードを選んでください。移行する場合のみ旧版をアンインストールし、下記の手順で公開版をインストールして権限付与と画面登録をやり直します。アンインストールするとアプリ内の設定とログが消えます。

## 初回セットアップ

### 1. APKとPCの準備

1. [プレリリース](https://github.com/pinshooo/FoldIME/releases/tag/v0.4.0-beta.1)のAssetsから [FoldIME-v0.4.0-beta.1-release.apk](https://github.com/pinshooo/FoldIME/releases/download/v0.4.0-beta.1/FoldIME-v0.4.0-beta.1-release.apk) をダウンロードします。ソースコードのZIPはインストールには使いません。
2. スマートフォンでAPKを開きます。許可を求められたら、今回使用したファイル管理アプリなどに限ってインストールを許可します。完了後に許可を戻せます。
3. PCで[Google公式 Platform-Tools](https://developer.android.com/tools/releases/platform-tools?hl=ja)をダウンロードし、ZIPを展開します。ADBはPCからUSB接続したAndroid端末にコマンドを送るためのツールです。

### 2. USBデバッグと接続確認

1. スマートフォンの「設定」→「端末情報」でビルド番号を7回タップして開発者向けオプションを有効にします。項目名は機種によって異なります。
2. 開発者向けオプションでUSBデバッグをONにし、データ通信対応のケーブルで端末を1台だけ接続します。ロックを解除し、自分の信頼できるPCからの接続だけを許可してください。
3. Windowsでは展開先の `adb.exe` が見えるフォルダを開き、エクスプローラーのアドレスバーに `powershell` と入力してEnterを押します。macOS・Linuxは `adb` のあるフォルダでターミナルを開き、以下の `.\adb` を `./adb` に置き換えます。
4. 次のコマンドを実行します。

```powershell
.\adb devices
```

端末の行に `device` と出れば接続成功です。`unauthorized` の場合は端末側で接続を許可して再実行します。空欄なら、ケーブル・USB接続モード・[Windows用USBドライバー](https://developer.android.com/studio/run/oem-usb?hl=ja)を確認してください。

### 3. 権限付与

[WRITE_SECURE_SETTINGS](https://developer.android.com/reference/android/Manifest.permission#WRITE_SECURE_SETTINGS) は保護されたシステム設定を変更できる強い権限です。FoldIMEが書き換えるのは既定のキーボード設定だけです。配布元を確認してから実行してください。

```powershell
.\adb shell pm grant dev.foldime android.permission.WRITE_SECURE_SETTINGS
```

通常は何も表示されずに完了します。FoldIMEを開いて「ADB権限」が「付与済み」になったことを確認します。失敗した場合は、現在のユーザーでアプリをインストールしたか、端末がコマンドを許可しているかを確認してください。付与後はPCを外し、USBデバッグをOFFにできます。[ADB公式ガイド](https://developer.android.com/tools/adb?hl=ja)

### 4. 開閉それぞれの設定

1. 自動切替をOFFにし、「システム設定」→「端末のキーボード設定」から使うキーボードを有効にします。音声入力専用のサービスは避けてください。
2. 端末を開き、「開いたとき」の「画面を登録」を押して、キーボード欄から使いたいものを選びます。
3. 端末を閉じ、「閉じたとき」にも同じ操作をします。「手動テスト」はその場でキーボードを変更します。
4. OriginOSでは下記の2項目を設定します。通知を許可してから自動切替をONにし、メモなどの入力欄で開閉してみてください。切替を確認するまで少し待ちます。

### OriginOSで必要な設定

FoldIMEの「バックグラウンド動作」から各一覧を開きます。

- **自動起動**でFoldIMEをONにします。再起動後の初回ロック解除時やAPK更新後に監視を再開するために必要です。
- **電力使用**でFoldIMEの「バックグラウンドでの電力使用を許可する」を選びます。監視中のプロセスが凍結されるのを防ぐために必要です。
- **通知設定**で監視通知を許可します。「要確認」はメーカー独自の許可状態をアプリから正確に取得できないことを示します。設定先で確認してください。Androidのバッテリー最適化とは別の項目です。

中国版X Fold6で確認した手順です。リンクが開けない場合は端末の設定で該当項目を検索してください。

## 困ったとき

| 症状 | 確認すること |
| --- | --- |
| 画面が不明 | 点灯中に内外を登録してください。解像度変更後は再登録が必要です。内外が同じ解像度の場合は判別できません。 |
| キーボードが切り替わらない | ADB権限とキーボードの有効状態を確認し、手動テストを試してください。入力欄の開き直しが必要な場合もあります。同じ画面で手動変更したIMEは次の開閉まで維持されます。 |
| 監視が止まる | OriginOSの2項目を確認してください。明示的な強制停止後は手動で開き直します。OS側の制限によっては自動復帰できません。 |
| 通知が出ない | アプリ通知と監視チャンネルの両方を確認します。監視状態はアプリ内でも確認できます。 |

利用をやめる場合は自動切替をOFFにし、端末設定で使用するキーボードを選び直します。権限を取り消す場合は、再度USBデバッグで接続して次を実行し、完了後にUSBデバッグをOFFにしてください。

```powershell
.\adb shell pm revoke dev.foldime android.permission.WRITE_SECURE_SETTINGS
```

## プライバシー・配布ファイルの確認

入力した文章は取得せず、インターネット権限も要求しません。設定と最新60行の診断ログを端末内に保存し、Androidのログにも出力します。ログを共有する際はキーボード識別子、時刻、プロセス情報などを確認してください。

- パッケージ名 `dev.foldime`、versionCode 9
- APK SHA-256 `3dde4168893160df13ba1d69439cc5680cbacf625b83156cf95d7529aa63e068`
- 署名証明書 SHA-256 `6add0a019ad4f8b2acf49e8236eeae4b46101c2d7e3898b19b24dab9315ca294`

Windowsではダウンロード先のPowerShellで `Get-FileHash .\FoldIME-v0.4.0-beta.1-release.apk -Algorithm SHA256` を実行し、上記と比較できます。署名はAndroid SDK Build Toolsの `apksigner verify --print-certs FoldIME-v0.4.0-beta.1-release.apk` で確認できます。

## ビルド

JDK 25、Android SDK 37、Build Tools 36.0.0で確認。環境変数 `JAVA_HOME` と `ANDROID_HOME` を設定し、プロジェクト直下で実行します。

```powershell
.\gradlew.bat :app:assembleRelease :app:testDebugUnitTest :app:lintRelease
```

release出力は未署名です。秘密鍵は含まれません。開発用には `:app:assembleDebug` を使用できます。

オリジナルコードは[MIT](LICENSE)です。[第三者ライセンス](THIRD_PARTY_NOTICES.md) · 関連アプリ [OriginSplit](https://github.com/pinshooo/OriginSplit)
