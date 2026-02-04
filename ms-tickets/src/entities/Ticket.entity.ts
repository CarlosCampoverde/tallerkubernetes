// /src/entities/Ticket.entity.ts
import { Column, Entity, PrimaryGeneratedColumn } from "typeorm";

export enum TicketEstado {
    ACTIVO = "activo",
    FINALIZADO = "finalizado",
    CANCELADO = "cancelado",
    EXPIRADO = "expirado"
}

@Entity("tickets")
export class Ticket {
    @PrimaryGeneratedColumn("uuid")
    id!: string;

    @Column({ name: "codigo_ticket", unique: true })
    codigoTicket!: string;

    @Column({ name: "persona_identificacion", nullable: false })
    personaIdentificacion!: string;

    @Column({ name: "persona_nombres", nullable: false })
    personaNombres!: string;

    @Column({ name: "vehiculo_placa", nullable: false })
    vehiculoPlaca!: string;

    @Column({ name: "vehiculo_marca", nullable: false })
    vehiculoMarca!: string;

    @Column({ name: "vehiculo_modelo", nullable: false })
    vehiculoModelo!: string;

    @Column({ name: "zona_nombre", nullable: false })
    zonaNombre!: string;

    @Column({ name: "espacio_codigo", nullable: false })
    espacioCodigo!: string;

    @Column({ name: "fecha_ingreso", type: "timestamptz", nullable: false })
    fechaIngreso!: Date;

    @Column({ name: "fecha_salida", type: "timestamptz", nullable: true })
    fechaSalida?: Date;

    @Column({
        name: "estado",
        type: "enum",
        enum: TicketEstado,
        default: TicketEstado.ACTIVO,
        nullable: false
    })
    estado!: TicketEstado;

    @Column({ name: "tiempo_estacionado", nullable: true })
    tiempoEstacionado?: string;

    @Column({ name: "created_at", type: "timestamptz", default: () => "CURRENT_TIMESTAMP" })
    createdAt!: Date;

    @Column({ name: "updated_at", type: "timestamptz", default: () => "CURRENT_TIMESTAMP" })
    updatedAt!: Date;
}