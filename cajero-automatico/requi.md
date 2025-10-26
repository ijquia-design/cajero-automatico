# Actividad Núcleo 3: Despliegue de una aplicación con base de datos

**Fecha de cierre:** lunes, 20 de octubre de 2025, 23:59

## Objetivo

Conectar un servicio tipo **Spring Boot** con una base de datos usando **JDBC / Hibernate**.

## Instrucciones

- Realiza **dos clases en Java** dentro de un mismo proyecto (package):
    - **Cliente**
        - Atributos: nombre, saldo de cuenta
        - Métodos: consultar saldo, consignar (aumenta saldo), retirar (disminuye saldo)
        - Usa **getters y setters** para los atributos.
    - **Cajero**
        - Puede consultar clientes
        - Consulta dinero disponible (por valor de billetes)
        - Consulta operaciones de saldo y egreso de los clientes

- Una vez tengas las dos clases (**cliente** y **cajero**), despliega como microservicio:
    - La primera pantalla indica si hay disponibilidad de todos los billetes o menciona qué valor hace falta.
    - Ejecuta en **Spring Boot** con al menos **3 clientes en la base de datos**.
    - Los clientes ingresan con **número de documento** (no tarjeta) y clave de 4 dígitos, permitiendo **máximo 3 intentos** antes de bloquear el usuario (**bloqueo por 10 minutos**).
    - Ya dentro, el cliente puede **retirar o transferir dinero** a otro cliente (el saldo se descuenta de su cuenta).
    - Al finalizar la operación, el cajero debe mostrar el saldo del cliente y **cerrar la cuenta**.
    - Si el cliente no interactúa dentro de **180 segundos**, también se debe cerrar la cuenta.

## Recursos de apoyo

- Spring Team, Spring Documentation v 5.7: [https://spring.io/quickstart](https://spring.io/quickstart)

## Criterios de calificación

| Criterio                        | Puntaje                                                         |
| ------------------------------- | --------------------------------------------------------------- |
| Entrega a tiempo                | 0: tardes/no entrega · 1: día final · 1.67: un día antes       |
| Cumple criterios pedidos        | 0: No hay dos clases · 1: clases funcionales pero falta calidad o una no funciona · 1.67: dos clases trabajando bien |
| Actividad funcional             | 0: código no compila/falla · 1: una clase falla · 1.67: códigos compilan y se visualizan en navegador   |