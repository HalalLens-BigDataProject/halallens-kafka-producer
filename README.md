# halallens-kafka-producer

The first stage of the **HalalLens** streaming pipeline.

This Scala app reads food products from the Open Food Facts dataset, adds an `event_time` to each product, and sends them one by one to the Kafka topic **`products-raw`** at a fixed rate (10–50 messages per second), so the data arrives like a real stream.

```
products_100k.jsonl ──► [ kafka-producer ] ──► products-raw ──► spark-cleaning
```

This repo also contains the script that creates all four Kafka topics used by the project.

---



## Dataset

Put the dataset file here:

```
data/products_100k.jsonl
```

- 100,000 products from Open Food Facts
- **One JSON object per line** (JSON Lines), UTF-8
- The file is too large for Git, so `data/` is in `.gitignore`. Each member keeps her own copy.

Each line in the file looks like this:

```json
{"code":"0000105000011","product_name":"Chamomile Herbal Tea","brands":"Lagg's","countries_tags":["en:united-states"],"ingredients_text":"CHAMOMILE FLOWERS.","ingredients_tags":["en:camomile-flower","en:herb","en:camomile"],"additives_tags":[]}
```

---

## How to run

### 1. Start Kafka

Start Kafka so that it listens on `localhost:9092`.

### 2. Create the topics (only once)

```bat
scripts\create-topics.bat
```

The script creates the four topics (it skips any that already exist), then lists all topics:

| Topic | Written by | Read by |
|---|---|---|
| `products-raw` | kafka-producer | spark-cleaning |
| `scan-requests` | web | spark-cleaning |
| `products-clean` | spark-cleaning | spark-bloom-filter |
| `products-classified` | spark-bloom-filter | spark-windowed |

Each topic has 1 partition and a replication factor of 1 (single local broker).

### 3. Run the producer

From the repo root:

```bash
sbt run
```

Expected output:

```
Sending products from data/products_100k.jsonl to 'products-raw' at 10 msg/s
Finished processing the dataset
Kafka Producer closed.
```

At 10 msg/s the full dataset takes about 2.8 hours. Stop it at any time with `Ctrl+C`.


---

## Output: messages on `products-raw`

- **Key:** none (`null`)
- **Value:** one product as a JSON string (UTF-8)

### Fields

| Field | Type | Example | Notes |
|---|---|---|---|
| `code` | string | `"0000105000011"` | Product barcode. Kept as a string so leading zeros are not lost |
| `product_name` | string or `null` | `"Chamomile Herbal Tea"` | `null` in a few products |
| `brands` | string or `null` | `"Lagg's"` | Can hold several brands separated by commas. `null` in some products |
| `countries_tags` | array of string | `["en:united-states"]` | |
| `ingredients_text` | string | `"CHAMOMILE FLOWERS."` | Free text as printed on the package |
| `ingredients_tags` | array of string | `["en:camomile-flower", "en:herb"]` | Normalized ingredient tags. Used for classification |
| `additives_tags` | array of string | `["en:e330", "en:e500"]` | Additives (E-numbers) in the product. Can be an empty array `[]` |
| `event_time` | string (ISO-8601, UTC) | `"2026-12-05T15:44:12.345Z"` | **Added by the producer**: the time the message was sent |

The producer leaves every dataset field exactly as it is and only adds `event_time`.

### Example message

```json
{
  "code": "0000105000011",
  "product_name": "Chamomile Herbal Tea",
  "brands": "Lagg's",
  "countries_tags": ["en:united-states"],
  "ingredients_text": "CHAMOMILE FLOWERS.",
  "ingredients_tags": ["en:camomile-flower", "en:herb", "en:camomile"],
  "additives_tags": [],
  "event_time": "2026-12-05T15:44:12.345Z"
}
```

### `event_time` format

`event_time` always has the same shape: `yyyy-MM-dd'T'HH:mm:ss.SSS'Z'`. It is in UTC and always has milliseconds.

The Spark jobs use it for the window and the watermark. To turn it into a timestamp in Spark:


---
