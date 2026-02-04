"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.PersonaService = void 0;
const fetchClient_1 = require("../utils/fetchClient");
class PersonaService {
    constructor() {
        this.getPersonaByIdentificacion = async (identificacion) => {
            const url = `${this.baseUrl}/personas/${identificacion}`;
            return await fetchClient_1.FetchClient.get(url);
        };
        this.getVehiculoByPlaca = async (placa) => {
            const url = `${this.baseUrl}/vehiculos/${placa}`;
            return await fetchClient_1.FetchClient.get(url);
        };
        /**
       * Verifica si un vehículo pertenece a una persona específica.
       * @param personaId - ID de la persona
       * @param vehiculoId - ID del vehículo
       * @returns Promise con booleano indicando si pertenece
       */
        this.validateVehiculoBelongsToPersona = async (personaId, vehiculoId) => {
            const url = `${this.baseUrl}/api/vehiculos/propietario/${personaId}`;
            const vehiculos = await fetchClient_1.FetchClient.get(url);
            return vehiculos.some(v => v.id === vehiculoId);
        };
        this.baseUrl = process.env.USER_SERVICE_URL || "http://localhost:8081/api/v1";
        if (!this.baseUrl) {
            throw new Error("USER_SERVICE_URL is not defined in environment variables");
        }
    }
}
exports.PersonaService = PersonaService;
