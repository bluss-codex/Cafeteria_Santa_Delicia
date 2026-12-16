# Cafeteria_Santa_Delicia
Examen DSY
Integrante: Felipe VIllar

Nombre del negocio y descripción: la cefeteria Santa delicia es una cafetería ficticia de Valparaíso. Además de vender café, recibe reservas de mesas, arrienda su salón para eventos privados y dicta talleres de pintura. el problema esta en que al no tener ninguna plataforma digital todo esta anotado en papel y mensajes asi que se hacen cobros duplicados sino es que cobros mal hechos. asi que necesita una aplicación de pc para registrar las reservas, ver sus estados y calcular los precios.

Elemento principal, sus datos comunes y sus tipos, con los datos propios de cada tipo y su rango o lista de opciones (C1):

Reserva. Datos comunes: descripción (obligatoria), fecha (desde hoy hasta 60 días más) y cantidad de personas (1 a 30).
  - Reserva de mesa: número de mesa (1 a 15) y zona (comedor interior, terraza o afuera ).
  - Evento privado: duración en horas (2 a 8) y tipo de evento (cumpleaños, reunión de trabajo o celebración).
  - Taller de pintura nivel (básico, intermedio o avanzado) y cantidad de sesiones (1 a 5).

Valor calculado y regla de cálculo de cada tipo (C2): precio de la reserva.
  - Reserva de mesa: 2.500 por persona, más 4.000 si la zona es terraza.
  - Evento privado: 30.000 por hora, más 2.000 por persona.
  - Taller de pintura: 12.000 por sesión, más 8.000 si el nivel es avanzado.

Comportamiento común y tipos que lo comparten (C3):
interfaz `Abonable` con el método `calcularAbono()`.
devuelve: un `double` con el 30 % del precio de la reserva. El precio usado ya incluye el descuento si llega a ser aplicable.
Quienes la implementan: Evento privado y Taller de pintura. Reserva de mesa no exige abono.
Donde se muestra: en la columna "Abono" de la tabla de la vista principal. Las reservas de mesa muestran "—" porque no exigen abono.

Entidad relacionada y sus datos (C4): Cliente, con RUT falso, nombre completo y numero de telefono, Un cliente puede tener varias reservas.
ej: Cliente, RUT: 21.112.908-K, Matias Renatto Avila Olivares, 943243210, 2 reservas.

Identificador único: formato y dos ejemplos válidos (C5): `R` + letra del tipo (M, E o T) + guion + cuatro dígitos (`R[MET]-dddd`). 
ej: RM-0021 y RT-0104.
reserva mesa - numero 0021, reserva taller - numero 0104 los numeros son identificadores

Valores del estado, en orden (C6): Pendiente, Confirmada, Realizada.

Para las variantes: límite de elementos por entidad relacionada (R2) y capacidad máxima de cada tipo (R3): máximo 3 reservas por cliente (R2); máximo 10 reservas de mesa, 2 eventos privados y 3 talleres sin realizar (R3).
