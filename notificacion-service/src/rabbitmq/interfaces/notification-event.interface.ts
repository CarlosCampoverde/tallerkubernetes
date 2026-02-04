export interface NotificationEvent {
  entityType: string;
  id: string;
  microservice: string;
  action: string;
  entityId: string;
  message: string;
  timestamp: string;
  data?: Record<string, any>;
  severity?: string;
  clientIp?: string;
  clientHostname?: string;
  clientMac?: string;
}
