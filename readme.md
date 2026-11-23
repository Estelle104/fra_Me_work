# fra_Me_work

Petit framework web Java inspiré de Spring MVC. Il fournit un servlet frontal, le routage vers des contrôleurs annotés, la liaison des paramètres de requête, le rendu de vues, les réponses JSON et une session simplifiée.

## Prérequis

- Java 17
- Maven
- Un conteneur de servlets compatible Jakarta Servlet 6.1 (par exemple une version récente de Tomcat)

## Construire le framework

Depuis la racine du dépôt :

```bash
mvn clean package
```

Le JAR est produit dans `target/fra_Me_work-1.0-SNAPSHOT.jar`. `build.sh` exécute également `mvn clean install` puis `mvn clean package`.

Le projet est publié comme JAR et non comme application web autonome. Pour l'utiliser, ajoutez ce JAR ainsi que ses dépendances (`spring-context`, Gson) au classpath de votre application web. L'API Servlet est déclarée en dépendance `provided` : elle doit être fournie par le conteneur.

## Configurer l'application web

Dans le `WEB-INF/web.xml` de l'application qui utilise le framework, déclarez le listener, le servlet frontal, son mapping et les paramètres d'initialisation. Exemple à adapter :

```xml
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_6_1.xsd"
         version="6.1">

    <context-param>
        <param-name>controller</param-name>
        <param-value>com.monapp.controller</param-value>
    </context-param>
    <context-param>
        <param-name>viewPrefix</param-name>
        <param-value>/WEB-INF/views/</param-value>
    </context-param>
    <context-param>
        <param-name>viewSuffix</param-name>
        <param-value>.jsp</param-value>
    </context-param>
    <context-param>
        <param-name>sessionUserKey</param-name>
        <param-value>user</param-value>
    </context-param>
    <context-param>
        <param-name>sessionRoleKey</param-name>
        <param-value>role</param-value>
    </context-param>

    <listener>
        <listener-class>com.framework.listener.ApplicationListener</listener-class>
    </listener>

    <servlet>
        <servlet-name>frontController</servlet-name>
        <servlet-class>com.framework.servlet.FrontControllerServlet</servlet-class>
        <!-- À activer si des actions reçoivent des fichiers UploadedFile. -->
        <multipart-config/>
    </servlet>
    <servlet-mapping>
        <servlet-name>frontController</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>
</web-app>
```

Le paramètre `controller` est obligatoire : il désigne le package racine parcouru au démarrage. Le listener initialise le contexte Spring et découvre les méthodes annotées. Les paramètres de session sont utilisés par les contrôles d'authentification et de rôle. Les chemins de vue sont formés avec `viewPrefix + nomDeVue + viewSuffix`.

## Créer un contrôleur

Les contrôleurs doivent être dans le package configuré et annotés avec `@Controller`. Chaque action routée porte `@UrlMapping`; la méthode HTTP par défaut est `GET`.

```java
package com.monapp.controller;

import com.framework.annotation.Controller;
import com.framework.annotation.Param;
import com.framework.annotation.UrlMapping;
import com.framework.util.ModelView;

@Controller
public class BonjourController {
    @UrlMapping("/bonjour")
    public ModelView bonjour(@Param("nom") String nom) {
        ModelView resultat = new ModelView();
        resultat.setView("bonjour");
        resultat.setAttribute("nom", nom);
        return resultat;
    }
}
```

Avec l'exemple de configuration précédent, cette action affiche `/WEB-INF/views/bonjour.jsp`. Une méthode peut aussi retourner directement le nom d'une vue (`String`). Les attributs de `ModelView` sont ajoutés à la requête avant le transfert vers la vue.

Pour une autre méthode HTTP, indiquez-la explicitement :

```java
@UrlMapping(value = "/bonjour", method = "POST")
public String enregistrer(@Param("nom") String nom) {
    // traiter la requête
    return "confirmation";
}
```

Les paramètres d'action doivent être annotés avec `@Param("nomDuChamp")`, sauf `com.framework.util.Session`, injectée automatiquement. Les types simples (chaînes, nombres, booléens, caractères et enums), les objets Java construits à partir de champs de formulaire, les `List<T>` avec indices continus (`items[0].nom`, `items[1].nom`) et `UploadedFile` sont pris en charge par le binder. Les tableaux ne sont pas pris en charge. Les objets de formulaire doivent avoir un constructeur sans argument.

Pour l'envoi de fichiers, la requête doit être multipart et le formulaire HTML utiliser `enctype="multipart/form-data"`; la configuration `<multipart-config/>` ci-dessus active le support côté servlet.

## Renvoyer du JSON

Ajoutez `@Json` à une action. Le framework sérialise sa valeur de retour avec Gson. Si elle retourne un `ModelView`, seuls ses attributs sont sérialisés.

```java
import com.framework.annotation.Json;

@Json
@UrlMapping("/api/bonjour")
public Object apiBonjour(@Param("nom") String nom) {
    return java.util.Map.of("message", "Bonjour " + nom);
}
```

## Sessions, authentification et rôles

Une action peut recevoir `Session` pour lire ou écrire des valeurs de session :

```java
@UrlMapping("/profil")
public ModelView profil(com.framework.util.Session session) {
    Object utilisateur = session.get("user");
    // ...
    return new ModelView();
}
```

Les actions portant `@AuthRequired` redirigent vers `/login` par défaut (ou vers le `loginUrl` précisé). Le framework vérifie la clé `sessionUserKey` configurée dans `web.xml`. `@RoleRequired({"ADMIN"})` vérifie le rôle avec la clé `sessionRoleKey`.

## Connexion à une base de données

**La connexion à la base de données n'est pas gérée par ce framework actuellement.** Le code ne contient ni gestionnaire de connexions JDBC, ni `DataSource`, ni configuration de base de données, ni intégration JPA/Hibernate; le `pom.xml` ne déclare pas non plus de pilote JDBC. Les contrôleurs peuvent effectuer eux-mêmes des accès aux données avec une bibliothèque ajoutée par l'application, mais cela relève de l'application et non des fonctionnalités fournies ici.

## Limites connues

- Les routes sont déclarées avec `@UrlMapping` et la méthode HTTP est `GET` par défaut.
- Une méthode d'action qui reçoit des paramètres doit annoter chaque paramètre de requête avec `@Param`; seule `Session` est injectée sans cette annotation.
- Les méthodes et fonctionnalités non décrites ci-dessus ne doivent pas être considérées comme prises en charge sans vérification du code.
