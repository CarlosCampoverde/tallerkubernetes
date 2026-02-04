import { Injectable } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { CreateNotificationDto } from '../dto/create-notification.dto';
import { Notification } from '../entities/notification.entity';
import { NotificationEvent } from 'src/rabbitmq/interfaces/notification-event.interface';

@Injectable()
export class NotificationService {
  constructor(
    @InjectRepository(Notification)
    private readonly notificationRepository: Repository<Notification>,
  ) {}

  async create(
    createNotificationDto: CreateNotificationDto,
  ): Promise<Notification> {
    const notification = this.notificationRepository.create({
      ...createNotificationDto,
      eventId: String(createNotificationDto.eventId),
    });

    return await this.notificationRepository.save(notification);
  }

  async findAll(): Promise<Notification[]> {
    return await this.notificationRepository.find();
  }

  async createFromEvent(event: NotificationEvent): Promise<Notification> {
    // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
    const clientIp = event.clientIp || event.data?.clientIp || 'unknown';
    // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
    const clientHostname =
      event.clientHostname || event.data?.clientHostname || 'unknown';
    // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
    const clientMac = event.clientMac || event.data?.clientMac || 'N/A';
    const notification = this.notificationRepository.create({
      eventId: event.id,
      microservice: event.microservice,
      entity: event.entityType,
      entityId: event.entityId,
      message: event.message,
      severity: event.severity ?? 'INFO',
      createdAt: new Date(),
      eventTimestamp: new Date(event.timestamp),
      read: false,
      processed: true,
      data: event.data,
      // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
      clientIp,
      // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
      clientHostname,
      // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
      clientMac,
    });

    return await this.notificationRepository.save(notification);
  }
}
