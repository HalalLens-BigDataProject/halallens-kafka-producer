
package producer

object ProducerConfig {

  // Kafka connection
  val bootstrapServers = "localhost:9092"

  // Kafka topic
  val topic = "products-raw"

  // Dataset path
  val datasetPath = "data/products_100k.jsonl"

  // Messages per second
  val messagesPerSecond = 10

}
