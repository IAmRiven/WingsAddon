# WingsAddon

Plugin Spigot/Paper que añade el comportamiento del encantamiento **Wings** para AdvancedEnchantments.

## Qué hace

- Detecta si el jugador lleva botas con el encantamiento `wings` nivel 1 de AdvancedEnchantments.
- Activa el vuelo solo si el jugador está dentro de una región de ProtectionStones donde es **owner** o **member**.
- Quita el vuelo al salir de la región, teletransportarse, cambiar de mundo, desconectarse, morir o quitarse la armadura encantada.

## Instalación

1. Compila con `mvn clean package`.
2. Coloca `target/WingsAddon-1.0.0.jar` en `plugins/`.
3. Asegúrate de tener instalados:
   - AdvancedEnchantments
   - ProtectionStones
   - WorldGuard/WorldEdit, requeridos por ProtectionStones
4. Añade el encantamiento `wings` dentro de `plugins/AdvancedEnchantments/enchantments.yml`.
   - Hay una plantilla con el bloque listo para copiar en `src/main/resources/advancedenchantments/enchantments.yml`.
   - No es un archivo separado para AdvancedEnchantments: debes copiar el bloque `wings:` dentro de su `enchantments.yml`.

## Comando

- `/wingsaddon reload` — recarga la configuración.

## Mensajes

El plugin genera `plugins/WingsAddon/messages.yml` automáticamente. Ahí puedes configurar el prefijo y todos los mensajes.

Los mensajes **ya no van en `config.yml`**. Si actualizas desde una versión antigua, el plugin eliminará automáticamente la sección vieja `messages:` de `config.yml` al iniciar.

Ejemplo:

```yml
prefix: "&8[&6KC&8] &r"

messages:
  flight-enabled: "&aSe ha activado el vuelo por entrar a una zona protegida donde tienes permisos."
```

Si no quieres que aparezcan los mensajes de activación/desactivación del vuelo para evitar spam, puedes desactivarlos así:

```yml
settings:
  send-flight-enabled: false
  send-flight-disabled: false
```

Después usa `/wingsaddon reload` para aplicar los cambios.

Con esa configuración el jugador verá algo como:

```text
[KC] Se ha activado el vuelo por entrar a una zona protegida donde tienes permisos.
```