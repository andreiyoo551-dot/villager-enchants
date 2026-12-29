BUILD (needs JDK 21)
1. Get a template from https://fabricmc.net/develop/template/ for 1.21.11 with Mojang mappings.
   (If there is no mappings option, build.gradle needs: mappings loom.officialMojangMappings())
2. Delete the template's "src" folder and copy in this "src" folder.
3. In the template folder run:  gradlew.bat build   (Mac/Linux: ./gradlew build)
4. The mod is in build/libs (the jar without "-sources").

INSTALL
Put that jar and Fabric API for 1.21.11 in your mods folder (Fabric Loader installed).
On a server, only the server needs them.

USE
Crouch + right-click a librarian, then click a book.
