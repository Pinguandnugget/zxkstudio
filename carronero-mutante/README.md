# Carroñero Mutante

Mod independiente de **zxkstudio** para Minecraft 1.21.1 / Fabric / Java 21. Usa GeckoLib 4.7.6.

El proyecto fuente completo se almacena como archivo XZ dividido en `.source/chunk-*.b64` para mantener el paquete de recursos pequeño. GitHub Actions reconstruye el archivo, valida su SHA-256 y compila el mod.

## Compilar localmente

Requisitos: Java 21, Gradle 8.10.2, Python 3 y FFmpeg.

Desde esta carpeta:

```bash
cat .source/chunk-00a.b64 .source/chunk-00b.b64 .source/chunk-00c1.b64 .source/chunk-00c2.b64 .source/chunk-00c3.b64 .source/chunk-01.b64 .source/chunk-02.b64 .source/chunk-03.b64 .source/chunk-04.b64 | base64 --decode > carronero-source.tar.xz
echo "f5f58f5c52d575ef325623ee06f2328c4662627afc501d80422b277d58a36ed4  carronero-source.tar.xz" | sha256sum -c
tar -xJf carronero-source.tar.xz --skip-old-files
sed -i '/import net.minecraft.entity.EntityType;/a import net.minecraft.entity.LivingEntity;' src/main/java/com/zxkstudio/carronero/CarroneroEntity.java
gradle build --no-daemon
```

El JAR compilado queda en `build/libs/carronero-mutante-1.0.0.jar`.

## Dependencias del juego

Instalar en servidor y clientes:
- Fabric Loader 0.16.14+
- Fabric API para 1.21.1
- GeckoLib Fabric 4.7.6+
- Java 21

## Comportamiento

- Aparece cerca de jugadores en combate, con menos del 40 % de vida, o con TNT/creepers a punto de explotar.
- Emerge de la tierra con excavación y partículas, en grupos de 2–3; límite de 4 por jugador y 12 en el área cargada cercana.
- Prioriza a jugadores heridos/recientemente involucrados en combate y recoge objetos tirados.
- Ataques con anticipación, dos zarpazos animados, efectos de corte, impacto y embestida.
- Rugido con preparación: inmoviliza durante 3 segundos, aplica oscuridad durante 5 segundos y comparte un enfriamiento de 25 segundos entre la manada.
- Botín: fragmento de caparazón mutante, pólvora y posibilidad de ojo de araña.
- Siete sonidos originales se generan de forma determinista durante la compilación; la acción de CI decodifica los siete OGG para comprobar que no estén dañados.

Comando de operador: `/carronero spawn`.
