# 🛒 CompraLista — Llista de la compra compartida (DevChallenge 2)

App Android feta amb **Kotlin + Jetpack Compose** per gestionar llistes de la compra que es poden compartir amb altres persones.

## 📥 Descarregar

- **APK**: a la secció [Releases](../../releases/latest) → `CompraLista.apk` (Android 7.0 o superior).
  Cal permetre "instal·lar apps de fonts desconegudes" al mòbil.
- **Vídeo de demostració**: [`video/compralista-demo.mp4`](video/compralista-demo.mp4)

## ✅ Requisits de l'enunciat

| Requisit | Com està resolt |
|---|---|
| Llista única i personal, compartible i editable per altres | Cada llista té un propietari i un **codi per compartir** (ex. `CL-8A92B`). Qui hi entra amb el codi la pot editar |
| Un usuari amb més d'una llista (pròpies i compartides) | Pestanyes amb totes les llistes de l'usuari: les seves i les que li han compartit (com un workspace de Notion) |
| Categories i productes: veure, crear, editar i eliminar | Qualsevol usuari amb accés pot fer-ho tot |
| Marcar productes com a completats sense eliminar-los | Casella de verificació; els completats passen a la secció «Completats» i compten al progrés |
| Categoria i producte amb nom obligatori | Validació al formulari i al repositori |
| Accessible pel professorat | APK a Releases + vídeo |

## ⭐ Característiques extra

1. **Classificació automàtica**: en escriure «llet» o «formatge» es classifica a *Làctics*; «taronges» a *Fruita i Verdura* (paraules clau en català, castellà i anglès).
2. **Etiquetes** per producte (`#Bonpreu`, `#Mercadona`, `#Urgent`…) i filtre per etiqueta.
3. **Catàleg de productes habituals** amb icones per afegir-los amb un toc.
4. Cerca de productes, barra de progrés i colors i icones per categoria.

## 👥 Com provar la compartició

L'app porta tres perfils de prova (**Marc**, **Anna** i **Joan**). Toca l'avatar de dalt a la dreta per canviar de perfil:
- Cada perfil només veu les seves llistes i les que li han compartit.
- Menú ⋮ → *Compartir llista* mostra el codi; amb un altre perfil, ⋮ → *Unir-se amb codi*.

## 🏗️ Arquitectura

```
Jetpack Compose (MainScreen + diàlegs)
        │
ShoppingRepository  ← únic punt d'accés a les dades
        │
   Room (SQLite local)  ⇄  Firebase Firestore (opcional, sincronització entre mòbils)
```

- **Room**: la pantalla sempre llegeix de la base de dades local, així funciona sense connexió.
- **Firestore**: si s'afegeix `app/google-services.json` d'un projecte Firebase, cada canvi es puja al núvol i arriba en temps real als altres mòbils. Sense aquest fitxer l'app funciona només en local.

## 🔧 Compilar

Obre el projecte amb Android Studio i executa `app`, o des del terminal:

```
gradlew assembleDebug
```

L'APK queda a `app/build/outputs/apk/debug/app-debug.apk`.
