# PurpleKits

## Budowanie
    mvn clean package
Gotowy plik: target/PurpleKits-1.0.0.jar (wrzuć do plugins/).

## Pierwszy kit
    /akit create start
    /akit edit start
    /akit setcooldown start 3600
    /akit seticon start

## LuckPerms
    /lp group default permission set purplekits.kit.start true
    /lp group vip permission set purplekits.kit.* true

## Uprawnienia
- purplekits.use: /kit (domyślnie wszyscy)
- purplekits.admin: /akit (OP)
- purplekits.kit.<nazwa>: dostęp do kitu (OP mają domyślnie)
- purplekits.cooldown.bypass: pomija cooldown

Pliki kits.yml i cooldowns.yml powstają w plugins/PurpleKits/ przy pierwszym zapisie.
