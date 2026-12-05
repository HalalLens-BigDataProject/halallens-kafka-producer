
package producer

object EntryPoint {

  def main(args: Array[String]): Unit = {

    val producer = KafkaProducerService.createProducer()

    try {

      val products = ProductReader.readProducts(ProducerConfig.datasetPath)
      val delay = 1000 / ProducerConfig.messagesPerSecond

      products.foreach { product =>
        KafkaProducerService.sendProduct(producer, product)
        Thread.sleep(delay)
      }

      println("Finished processing the dataset")

    } catch {

      case exception: Exception =>
        println(s"Error: ${exception.getMessage}")

    } finally {

      KafkaProducerService.closeProducer(producer)
      println("Kafka Producer closed.")

    }

  }

}
