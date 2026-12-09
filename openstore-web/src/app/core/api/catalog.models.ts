export interface Producto {
  id: number;
  sku: string;
  descripcion: string;
  unidadMedida: string;
  admiteDecimales: boolean;
  costoUnitario: number;
}

export interface Division {
  id: number;
  codigo: string;
  nombre: string;
}

export interface MotivoMerma {
  id: number;
  codigo: string;
  descripcion: string;
  requiereLote: boolean;
}
