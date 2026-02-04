import { FetchClient } from './../utils/fetchClient';
interface ZoneResponse {
  id: string;
  name: string;
  description: string;
  capacity: number;
  type: string;
  isActive: boolean;
}

interface SpaceResponse {
  id: string;
  code: string;
  status: string;
  isReserved: boolean;
  zoneId: string;
  zoneName: string;
  priority: number;
}

export class ZoneService {
  private baseUrl: string;

  constructor(){
    this.baseUrl = process.env.ZONE_SERVICE_URL || "http://localhost:8082/api";
    if (!this.baseUrl) {
      throw new Error("ZONE_SERVICE_URL is not defined in environment variables");
    }
  }

  getAllZones = async (): Promise<ZoneResponse[]> => {
    const url = `${this.baseUrl}/zones`;
    return await FetchClient.get<ZoneResponse[]>(url);
  }

  /**
   * Obtiene una zona específica por su ID.
   * @param zoneId - ID de la zona a buscar
   * @returns Promise con la zona encontrada
   */
  getZoneById = async (zoneId: string): Promise<ZoneResponse> => {
    const url = `${this.baseUrl}/zones/${zoneId}`;
    return await FetchClient.get<ZoneResponse>(url);
  };

  getAvailableSpaces = async (): Promise<SpaceResponse[]> => {
    const url = `${this.baseUrl}/spaces/available`;
    return await FetchClient.get<SpaceResponse[]>(url);
  }
  
  getAvailableSpacesByZone = async (zoneId: string): Promise<SpaceResponse[]> => {
    const url = `${this.baseUrl}/zones/${zoneId}/spaces/available`;
    return await FetchClient.get<SpaceResponse[]>(url);
  }

  /**
   * Actualiza el estado de un espacio (por ejemplo, marcarlo como ocupado).
   * @param spaceId - ID del espacio a actualizar
   * @param status - Nuevo estado (AVAILABLE, OCCUPIED, MAINTENANCE)
   * @returns Promise con el espacio actualizado
   */
  updateSpaceStatus = async (spaceId: string, status: string): Promise<SpaceResponse> => {
    try {
        console.log(`Actualizando espacio ${spaceId} a estado: ${status}`);
        
        // 1. Primero obtener el espacio actual
        const getUrl = `${this.baseUrl}/spaces/${spaceId}`;
        console.log('Obteniendo espacio con URL:', getUrl);
        
        const space = await FetchClient.get<SpaceResponse>(getUrl);
        console.log('Espacio obtenido:', space);
        
        // 2. Actualizar solo el estado (y mantener otros campos)
        const updateUrl = `${this.baseUrl}/spaces/${spaceId}`;
        const updateData = {
            code: space.code,
            status: status,  // "OCCUPIED" o "AVAILABLE"
            priority: space.priority,
            zoneId: space.zoneId,
            // isReserved: false  // Si está ocupado, no está reservado
        };
        
        console.log('Actualizando con URL:', updateUrl);
        console.log('Datos de actualización:', updateData);
        
        const updated = await FetchClient.put<SpaceResponse>(updateUrl, updateData);
        console.log('Espacio actualizado:', updated);
        
        return updated;
    } catch (error: unknown) {
        const message = error instanceof Error ? error.message : String(error);
        console.error('Error actualizando espacio:', message);
        throw new Error(`No se pudo actualizar el espacio: ${message}`);
    }
  };

  /**
   * Obtiene un espacio específico por su código.
   * @param code - Código del espacio a buscar
   * @returns Promise con el espacio encontrado
   */
  getSpaceByCode = async (code: string): Promise<SpaceResponse> => {
    const url = `${this.baseUrl}/spaces`;
    const allSpaces = await FetchClient.get<SpaceResponse[]>(url);
    
    const space = allSpaces.find(s => s.code === code);
    if (!space) {
      throw new Error(`Espacio con código ${code} no encontrado`);
    }
    
    return space;
  };
}