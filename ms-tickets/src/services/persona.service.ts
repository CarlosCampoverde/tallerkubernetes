import { FetchClient } from "../utils/fetchClient";

interface PersonaResponse {
    id: string;
    identificacion: string; //cedula o ruc
    nombre: string; //nombres completos - razon social
    email: string;
    telefono: string;
    tipoPersona: string; //natural o juridica
    active: boolean;
}

interface VehiculoResponse {
    id: string;
    placa: string;
    marca: string;
    modelo: string;
    color: string;
    anioFabricacion: string;
    tipoVehiculo: string; //carro, moto, camioneta, etc.
    propietarioId: string;
    nombrePropietario: string;
    fechaRegistro: string; //string formateado
    impuesto: number;
    activo: boolean;
}

export class PersonaService {
    private baseUrl: string;
    constructor() {
        this.baseUrl = process.env.USER_SERVICE_URL || "http://localhost:8083/api/v1";
        if (!this.baseUrl) {
        throw new Error("USER_SERVICE_URL is not defined in environment variables");
        }
    }

    getPersonaByIdentificacion = async (identificacion: string): Promise<PersonaResponse> => {
        const url = `${this.baseUrl}/personas/${identificacion}`;
        return await FetchClient.get<PersonaResponse>(url);
    }

    getVehiculoByPlaca = async (placa: string): Promise<VehiculoResponse> => {
        const url = `${this.baseUrl}/vehiculos/${placa}`;
        return await FetchClient.get<VehiculoResponse>(url);
    }

    /**
   * Verifica si un vehículo pertenece a una persona específica.
   * @param personaId - ID de la persona
   * @param vehiculoId - ID del vehículo
   * @returns Promise con booleano indicando si pertenece
   */
    validateVehiculoBelongsToPersona = async (personaIdentificacion: string, vehiculoPlaca: string): Promise<boolean> => {
        const url = `${this.baseUrl}/vehiculos/propietario/${personaIdentificacion}`;
        const vehiculos = await FetchClient.get<VehiculoResponse[]>(url);
        
        return vehiculos.some(v => v.placa === vehiculoPlaca && v.activo === true);
    };
}