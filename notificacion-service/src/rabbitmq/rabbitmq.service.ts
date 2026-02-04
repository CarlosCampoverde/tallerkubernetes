import {
  Injectable,
  Logger,
  OnModuleDestroy,
  OnModuleInit,
} from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import * as amqp from 'amqplib';
import { NotificationService } from '../notifications/service/notification.service';
import { NotificationEvent } from './interfaces/notification-event.interface';

@Injectable()
export class RabbitMQService implements OnModuleInit, OnModuleDestroy {
  private readonly logger = new Logger(RabbitMQService.name);
  private connection: any;
  private channel: any;
  private readonly exchangeName = 'Notificaciones.Exchange';
  private readonly queueName = 'Notificaciones.Queue';
  private readonly routingKey = 'notificaciones';

  constructor(
    private readonly configService: ConfigService,
    private readonly notificationService: NotificationService,
  ) {}

  async onModuleInit() {
    this.logger.log(' RabbitMQService inicializado');
    await this.connect();
    await this.setupQueue();
  }

  async onModuleDestroy() {
    await this.closeConnection();
  }

  private async connect(): Promise<void> {
    try {
      const host = this.configService.get<string>('RABBITMQ_HOST', 'localhost');
      const port = this.configService.get<number>('RABBITMQ_PORT', 5672);
      const username = this.configService.get<string>(
        'RABBITMQ_USERNAME',
        'guest',
      );
      const password = this.configService.get<string>(
        'RABBITMQ_PASSWORD',
        'guest',
      );
      const connectionString = `amqp://${username}:${password}@${host}:${port}`;

      this.logger.log(` Conectando a RabbitMQ: ${connectionString}`);

      // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
      this.connection = (await amqp.connect(connectionString)) as any;
      // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment, @typescript-eslint/no-unnecessary-type-assertion, @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      this.channel = (await this.connection.createChannel()) as any;

      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.assertExchange(this.exchangeName, 'topic', {
        durable: true,
      });
      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.assertQueue(this.queueName, { durable: true });
      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.bindQueue(
        this.queueName,
        this.exchangeName,
        this.routingKey,
      );

      this.logger.log(' Conectado a RabbitMQ correctamente');
      this.logger.log(` Exchange: ${this.exchangeName}`);
      this.logger.log(` Queue: ${this.queueName}`);

      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.consume(
        this.queueName,
        async (msg: amqp.ConsumeMessage | null) => {
          if (!msg) return;

          try {
            // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
            const content = JSON.parse(msg.content.toString());
            this.logger.log(` Mensaje recibido: ${JSON.stringify(content)}`);

            await this.notificationService.createFromEvent(content);
            // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
            this.channel.ack(msg);
            this.logger.log(' Mensaje procesado correctamente');
          } catch (error) {
            this.logger.error(' Error procesando mensaje:', error);
            // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
            this.channel.nack(msg, false, false);
          }
        },
      );

      this.logger.log(' Escuchando mensajes en la cola...');
    } catch (error) {
      // eslint-disable-next-line @typescript-eslint/no-unsafe-member-access
      this.logger.error(' Error conectando a RabbitMQ:', error.message);
      this.logger.error(' Reintentando en 5 segundos...');
      // eslint-disable-next-line @typescript-eslint/no-misused-promises
      setTimeout(() => this.connect(), 5000);
    }
  }

  private async closeConnection(): Promise<void> {
    try {
      if (this.channel) {
        // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
        await this.channel.close();
      }
      if (this.connection) {
        // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
        await this.connection.close();
      }
      this.logger.log(' Conexión a RabbitMQ cerrada');
    } catch (error) {
      this.logger.error(' Error al cerrar la conexión a RabbitMQ', error);
    }
  }

  private async setupQueue(): Promise<void> {
    try {
      // Declarar exchange
      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.assertExchange(this.exchangeName, 'topic', {
        durable: true,
      });

      // Declarar cola
      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.assertQueue(this.queueName, {
        durable: true,
      });

      // Enlazar cola al exchange
      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.bindQueue(
        this.queueName,
        this.exchangeName,
        this.routingKey,
      );

      this.logger.log(`Cola ${this.queueName} configurada correctamente`);
    } catch (error) {
      this.logger.error('Error configurando la cola:', error);
      throw error;
    }
  }

  private async consumeMessages(): Promise<void> {
    try {
      // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
      await this.channel.consume(
        this.queueName,
        async (message: amqp.ConsumeMessage | null) => {
          if (message) {
            try {
              const contentString = message.content.toString();
              this.logger.debug(`Mensaje recibido: ${contentString}`);

              const content = JSON.parse(contentString) as NotificationEvent;

              this.logger.log(
                `Nueva notificación recibida: ${content.action} - ${content.entityType}`,
              );
              this.logger.debug(
                `Timestamp recibido: ${content.timestamp}, tipo: ${typeof content.timestamp}`,
              );

              // Parsear el timestamp correctamente
              let eventTimestamp: Date;
              if (content.timestamp) {
                try {
                  // Intentar parsear como ISO string
                  eventTimestamp = new Date(content.timestamp);

                  // Si es inválido, usar fecha actual
                  if (Number.isNaN(eventTimestamp.getTime())) {
                    this.logger.warn(
                      `Timestamp inválido: ${content.timestamp}, usando fecha actual`,
                    );
                    eventTimestamp = new Date();
                  }
                } catch (error) {
                  this.logger.warn(
                    `Error parseando timestamp: ${error}, usando fecha actual`,
                  );
                  eventTimestamp = new Date();
                }
              } else {
                this.logger.warn(
                  `Timestamp no proporcionado, usando fecha actual`,
                );
                eventTimestamp = new Date();
              }

              // Guardar en base de datos
              await this.notificationService.create({
                eventId: content.id,
                microservice: content.microservice,
                action: content.action,
                // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
                entityType: content.entityType,
                entityId: content.entityId,
                message: content.message,
                eventTimestamp: eventTimestamp.toISOString(), // Enviar como ISO string
                data: content.data || {},
                severity: content.severity || 'INFO',
              });

              // Confirmar recepción del mensaje
              // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
              this.channel.ack(message);
            } catch (error) {
              this.logger.error('Error procesando mensaje:', error);
              this.logger.error(
                'Contenido del mensaje:',
                message.content.toString(),
              );

              // Rechazar mensaje (no lo reintenta)
              // eslint-disable-next-line @typescript-eslint/no-unsafe-call, @typescript-eslint/no-unsafe-member-access
              this.channel.nack(message, false, false);
            }
          }
        },
        {
          noAck: false, // Confirmación manual
        },
      );

      this.logger.log(`Consumiendo mensajes de la cola: ${this.queueName}`);
    } catch (error) {
      this.logger.error('Error iniciando consumo de mensajes:', error);
      throw error;
    }
  }
}
