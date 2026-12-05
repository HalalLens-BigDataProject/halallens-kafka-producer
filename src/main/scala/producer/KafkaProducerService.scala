
package producer

import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringSerializer
import com.fasterxml.jackson.databind.ObjectMapper

import java.util.Properties
import java.time.{Instant, ZoneOffset}
import java.time.format.DateTimeFormatter

object KafkaProducerService {

  private val mapper = new ObjectMapper()

  private val eventTimeFormat =
    DateTimeFormatter
      .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
      .withZone(ZoneOffset.UTC)

  def createProducer(): KafkaProducer[String, String] = {

    val properties = new Properties()
    properties.put("bootstrap.servers", ProducerConfig.bootstrapServers)
    properties.put("key.serializer", classOf[StringSerializer].getName)
    properties.put("value.serializer", classOf[StringSerializer].getName)
    properties.put("acks", "all")
    properties.put("enable.idempotence", "true")

    new KafkaProducer[String, String](properties)
  }

  private def addEventTime(product: String): String = {

    val productJson = mapper.readTree(product)
    val productObject = productJson.asInstanceOf[
      com.fasterxml.jackson.databind.node.ObjectNode
    ]

    productObject.put("event_time", eventTimeFormat.format(Instant.now()))
    mapper.writeValueAsString(productObject)
  }

  def sendProduct(producer: KafkaProducer[String, String], product: String): Unit = {

    val updatedProduct = addEventTime(product)
    val record = new ProducerRecord[String, String](ProducerConfig.topic, updatedProduct)
    producer.send(record)
  }

  def closeProducer(producer: KafkaProducer[String, String]): Unit = {
    producer.flush()
    producer.close()
  }

}
