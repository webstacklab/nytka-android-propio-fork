# Nytka Android Propio Fork

Fork propio de [nytka-app/android](https://github.com/nytka-app/android), mantenido aparte porque el proyecto original está en pausa. En el teléfono aparece como **Nytka Propio**.

Compilación privada basada en [Nytka Android v0.26.4](https://github.com/nytka-app/android/releases/tag/v0.26.4). Conserva la grabación con el micrófono del teléfono y la sincronización con el servidor Nytka. Retira la detección de la aplicación que reproduce contenido, incluido su acceso a las notificaciones de otras apps. Conserva la notificación propia de grabación.

El identificador del piloto es `io.github.nytka_app.piloto`. Se instala como una app separada y usa una firma propia y estable. La configuración del servidor y las credenciales se introducen durante la conexión desde el teléfono.

Cada etiqueta `piloto-N` en GitHub dispara una compilación firmada (build N). La Release privada se titula «Nytka Android Propio Fork 0.26.4 · build N» e incluye `nytka-android-propio-fork-0.26.4-N.apk` y `SHA256SUMS.txt`. Para publicar una actualización, usa el siguiente número de etiqueta. GitHub Actions usa los secretos `NYTKA_PILOT_KEYSTORE` y `NYTKA_PILOT_PASSWORD`. Conviene conservar la copia privada de la clave para que Android acepte actualizaciones.

Desde el Honor, activa Tailscale, abre la Release privada con tu cuenta de GitHub y descarga el APK. Introduce la dirección y el token mediante la guía del servidor que está en `MyProjects/nytka-piloto`. Elige configurar el colgante más tarde y activa **Dispositivo → Micrófono del teléfono**.

Desde la build 6 hay dos atajos para grabar sin entrar en la app (actívala antes una vez desde **Device** para conceder micrófono y notificaciones): el widget **Phone microphone** (mantén pulsado el inicio → Widgets → Nytka Propio → Phone microphone; botón Record/Stop) y el botón **Nytka** de la cortina de ajustes rápidos (despliega la cortina → lápiz o Editar → arrastra **Nytka** a los botones activos).
