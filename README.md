# PROCESADOR DE LENGUAJES

Este trabajo de un procesador de lenguaje se ha hecho en gradle (java).
Para poder conseguir el .jar para ejecutarlo realice los siguientes pasos

## Windows
1-Limpie el contenido anterior
```
gradlew.bat clean build
```

## Linux
*Nota: Elimine los .\ si se encuentra en CMD* 

1- Para contenido anterior (o eleminiar una compilacion anterior): 

```Powershel
.\gradlew.bat clean
```

2- Compile y cree el ejecutble

```Powershell
.\gradlew.bat build 
```
Nótese que este se creara en la ruta \app\bin\libs

## Linux

1- Darle permisos al ejecutable `gradlew`

```bash
chmod +x gradlew
```

2- Para contenido anterior (o eleminiar una compilacion anterior): 

```bash
./gradlew clean
```

3- Compile y cree el ejecutble

```bash
./gradlew build 
```

Nótese que este se creara en la ruta /app/bin/libs


# Ejecucion
Tanto en linux como en windows la forma de ejecutar el jar es el mismo

```terminal
java -jar app/build/libs/MiPrograma.jar
```
En windows si falla cambie las / por \

## Anexo
- Para conseguir el jar se ha usado la dependencia Uberjar (Fatjar): https://www.hermanbarrantes.dev/jar-ejecutable-con-gradle/
- Para conseguir la estructura inicial se ha usado un initializr: https://gradle-initializr.cleverapps.io/