import { Component, computed, input } from '@angular/core';
import { ETIQUETA_ESTADO, EstadoOrden } from '../../modelos/orden';

const CLASES: Record<EstadoOrden, string> = {
  PENDIENTE: 'pill-warn',
  EN_DIAGNOSTICO: 'pill-info',
  EN_REPARACION: 'pill-work',
  TERMINADO: 'pill-ok',
  ENTREGADO: 'pill-done',
};

/** Etiqueta de color para mostrar el estado de una orden (la clase "pill" está en styles.css). */
@Component({
  selector: 'app-estado-badge',
  template: `<span class="pill" [class]="clase()">{{ etiqueta() }}</span>`,
})
export class EstadoBadge {
  readonly estado = input.required<EstadoOrden>();

  protected readonly etiqueta = computed(() => ETIQUETA_ESTADO[this.estado()]);
  protected readonly clase = computed(() => CLASES[this.estado()]);
}
