# スグバイ (Sugubai) 🚀

> **今日、スグ働け！**
> 雇用主と求職者を **条件検索・地図探索・AI自然語検索** でつなぐ、Spring Boot ベースの求人求職マッチングアプリ
> 対象エリア：東京23区

<br>

## 🛠 Tech Stack

| カテゴリ | 技術 |
|----------|------|
| Backend | Java 17, Spring Boot 3.4, Spring Security 6 |
| ORM / DB Access | MyBatis 3（Mapper XML + `mapUnderscoreToCamelCase`） |
| Database | MySQL (InnoDB, utf8mb4) |
| Frontend | Thymeleaf, Bootstrap, JavaScript |
| Map | Google Maps API（lat/lng 保存・マーカー表示） |
| AI | OpenAI API（GPT-4o-mini）— 自然語から検索条件を JSON 抽出 |
| Auth | フォームログイン + OAuth2 Client（準備済み） |
| File | ファイルアップロード（UUID リネーム・stored_name 分離保存） |
| Build | Gradle |
| i18n | 日本語 / 韓国語 / 英語 対応（`messages_ja/ko/en.properties`） |

<br>

## 📐 システムアーキテクチャ

```
Client (Browser)
    ↓
Spring Security 6  ─── 認証 / Role ベース認可（ADMIN / EMPLOYER / WORKER）
    ↓
Controller         ─── リクエスト処理・バリデーション
    ↓
Service            ─── ビジネスロジック / @Transactional
    ↓
Mapper (MyBatis)   ─── Mapper XML で SQL 管理・データアクセス
    ↓
MySQL              ─── UNIQUE 制約・インデックスで整合性・性能を確保
```

<br>

## 👥 ユーザーロール (Role)

| Role | 主な権限 |
|------|----------|
| 👔 EMPLOYER（雇用主） | 求人登録・応募者管理・店舗ロゴアップロード・コミュニティ（雇用主ギャラリー） |
| 👷 WORKER（求職者） | 条件検索・地図探索・AI検索・求人応募・履歴書アップロード・コミュニティ（求職者ギャラリー） |
| 🛡️ ADMIN（管理者） | 全メンバー一覧・コメント管理・ダッシュボード（統計） |

<br>

## ✨ 主な機能

### 1. 会員登録 & 認証
- Role（EMPLOYER / WORKER）を登録時に選択
- WORKER：履歴書ファイル（`RESUME`）のアップロード対応
- EMPLOYER：店舗ロゴ（`STORE_LOGO`）のアップロード対応
- パスワードは `BCryptPasswordEncoder` でハッシュ化
- ログイン失敗時のエラーメッセージ・ログアウト後メッセージ対応

### 2. 求人登録 & 管理（EMPLOYER）
- `ROLE_EMPLOYER` 専用ページ（Spring Security でアクセス制御）
- 求人登録：期間・時間・休憩時間・給与・勤務曜日・住所 → `latitude / longitude` を DB 保存（地図連動）
- 店舗ロゴアップロード：UUID リネーム + `user_file` テーブル管理（登録・マイページ更新の両方で対応）
- 応募者管理：PENDING → **APPROVED / REJECTED** ステータス更新
  - 1人を選択確定（APPROVED）すると同じ求人の他応募者を自動で REJECTED に一括更新（`@Transactional`）
- マイページ：自分の求人一覧（応募者数付き）・応募者詳細確認

### 3. 条件フィルター検索
- 地域（東京23区）・期間（`periodStart / periodEnd`）・曜日・時間帯・キーワードで複合フィルタリング
- キーワードはサービス層でインメモリフィルタリング（`workContent` + `taskSummary` 対象）
- 日付・ステータス・作成者カラムにインデックス設計で検索性能を最適化

### 4. AI 自然語検索（OpenAI GPT-4o-mini）
- 自由テキスト入力（例：「来週月曜 新宿で軽作業したい」）→ OpenAI API（`/v1/chat/completions`）へ送信
- GPT が `region / workStartDate / workEndDate / workDays / keywords` の JSON に変換して返却
- 抽出した条件を `/jobs?region=...&periodStart=...` にリダイレクトして既存検索と連携
- APIキー未設定 or 抽出失敗時はフォールバックメッセージを表示してフォーム検索へ誘導

### 5. Google Maps 地図表示
- 求人詳細ページで `latitude / longitude` を元にマーカー表示
- `ward.*` メッセージプロパティで東京23区の住所を多言語表示

### 6. マイページ
- **WORKER**：応募中の求人一覧（`PENDING / APPROVED / REJECTED` 状態表示）・勤務履歴（勤務終了日が今日以前）
- **EMPLOYER**：自分の求人一覧・各求人の応募者一覧・応募者詳細・採用確定操作
- プロフィール編集（パスワード変更・店舗ロゴ更新など）

### 7. コミュニティ（匿名ギャラリー形式）
- **雇用主ギャラリー**（`community_type=EMPLOYER`）・**求職者ギャラリー**（`community_type=WORKER`）の2掲示板
- 投稿・コメントは匿名表示（「作成者XXXXX」形式）
- ログインユーザーのみ利用可能

### 8. ブログ
- 記事の作成・編集・削除 + コメント機能
- ログイン不要で閲覧可能

### 9. 管理者（ADMIN）
- ダッシュボード：総会員数・総求人数・総コメント数を集計表示
- メンバー一覧：全ユーザーの ID / 名前 / Role / 登録日 / 有効状態を確認
- コメント管理：不適切コメントの削除

<br>

## 🗄 DB 設計

```
user
├── id (PK)
├── username (UNIQUE)
├── password               ← BCrypt ハッシュ
├── role_type              ← EMPLOYER / WORKER / ADMIN
├── workplace_name
├── business_number
├── bank_name / account_number / account_holder
└── enabled

job_post
├── id (PK)
├── user_id (FK → user)   ← 雇用主
├── title
├── address / address_detail
├── latitude / longitude   ← Google Maps 連携
├── work_start_date / work_end_date
├── work_start_time / work_end_time
├── break_start_time / break_end_time
├── work_days              ← 曜日カンマ区切り（例: 月,火）
├── wage_type / wage_amount
├── recruit_count
└── status

job_application
├── id (PK)
├── job_post_id (FK → job_post)
├── user_id (FK → user)
├── status                 ← PENDING / APPROVED / REJECTED
└── UNIQUE(job_post_id, user_id)  ← 重複応募を DB レベルで防止

user_file
├── id (PK)
├── user_id (FK → user)
├── file_type              ← RESUME（求職者）/ STORE_LOGO（雇用主）
├── original_name
├── stored_name            ← UUID リネーム済みファイル名
└── file_path

community_post / community_comment
├── user_id (FK → user)
├── community_type         ← EMPLOYER / WORKER
└── view_count 等

blog_post / comment
└── user_id (FK → user), 作成日時 等
```

**主なリレーション**
- `user` 1:N `job_post`
- `job_post` 1:N `job_application`
- `user` 1:N `job_application`
- `UNIQUE(job_post_id, user_id)` → 重複応募を DB + サービス層の二重チェックで防止

<br>

## 🔧 問題解決

| 課題 | 解決策 |
|------|--------|
| 重複応募の防止 | `UNIQUE(job_post_id, user_id)` 制約 + サービス層の事前チェックで二重防御 |
| 条件検索の性能 | 日付・ステータス・作成者カラムにインデックスを設計して最適化 |
| AI 検索の失敗時 | APIキー未設定 or 抽出失敗 → フォールバックメッセージで通常検索へ誘導 |
| 採用確定の整合性 | APPROVED 更新と同時に同求人の他応募者を REJECTED に一括更新（`@Transactional`） |
| ファイルの安全管理 | UUID リネーム + `stored_name` 分離保存で元ファイル名を外部に非公開 |
| 住所の多言語対応 | `messages_ja/ko/en.properties` の `ward.*` キーで23区名を各言語に解決 |

<br>

## 🌏 多言語対応 (i18n)

`messages_ja.properties` / `messages_ko.properties` / `messages_en.properties` で UI テキストを管理。
日本語・韓国語・英語の3言語に対応。東京23区名も各言語プロパティで解決。

<br>

## ⚙️ 環境変数

| 変数名 | 説明 |
|--------|------|
| `SPRING_DATASOURCE_URL` | DB 接続 URL |
| `SPRING_DATASOURCE_USERNAME` | DB ユーザー名 |
| `SPRING_DATASOURCE_PASSWORD` | DB パスワード |
| `FILE_UPLOAD_PATH` | ファイル保存先（デフォルト: `/var/app/uploads`） |
| `openai.api-key` | OpenAI API キー（未設定時は AI 検索を無効化） |
| `google.maps.api-key` | Google Maps API キー |

```bash
java -jar app.jar --spring.profiles.active=prod \
  --SPRING_DATASOURCE_URL=jdbc:mysql://... \
  --SPRING_DATASOURCE_USERNAME=xxx \
  --SPRING_DATASOURCE_PASSWORD=*** \
  --openai.api-key=sk-*** \
  --google.maps.api-key=***
```

<br>

## 🗺 今後の改善予定

- [ ] 応募ステータス変更時のメール・プッシュ通知
- [ ] サーバーサイドでの半径検索・マーカークラスタリング
- [ ] レビュー・評価ベースの AI 推薦高度化
- [ ] Redis キャッシュ・セッション最適化
- [ ] Docker / CI・CD パイプライン整備
- [ ] Service・Mapper のユニットテスト実装

<br>

## 👤 開発者

**ユ・グンチャン（유근찬）**
📧 yukunchan1233@gmail.com
🐙 [GitHub](https://github.com/yukunchan1233-creator/myProject)
