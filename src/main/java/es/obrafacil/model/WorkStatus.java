package es.obrafacil.model;

/**
 * Estados posibles de una obra.
 * Se guardan en la base de datos como texto (PENDIENTE, EN_CURSO, FINALIZADA).
 */
public enum WorkStatus {
    PENDIENTE,
    EN_CURSO,
    FINALIZADA
}
