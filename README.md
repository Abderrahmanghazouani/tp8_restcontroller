# TP 8 : Spring @RestController – API REST bancaire (JSON, XML, Swagger)

Le même CRUD bancaire que le TP7, mais écrit avec **Spring MVC** : `@RestController`, `ResponseEntity`, une documentation **Swagger / OpenAPI** et le support **XML** via Jackson.

| | |
|---|---|
| Stack | Spring Boot 3.3.5, Spring Web, Spring Data JPA, H2, Lombok, springdoc-openapi 2.6, jackson-dataformat-xml |
| Port | **8086** (l'énoncé utilise 8082, déjà occupé chez moi ; les TP7, TP8 et TP11 tournent en même temps sur 8085, 8086 et 8087) |
| Swagger UI | http://localhost:8086/swagger-ui.html |
| Lancement | `run.bat` ou `mvn spring-boot:run` |

## Structure
```
src/main/java/ma/rest/spring/
├── MsBanqueApplication.java          # main + 3 comptes de test
├── entities/Compte.java              # @Entity + @JacksonXmlRootElement(localName="compte")
├── entities/TypeCompte.java
├── repositories/CompteRepository.java
└── web/
    ├── CompteController.java         # @RestController @RequestMapping("/banque")
    └── GlobalExceptionHandler.java   # @RestControllerAdvice : 400 lisible
```

## Code clé
```java
@RestController
@RequestMapping("/banque")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})   // client React du TP9
public class CompteController {

    @GetMapping(value = "/comptes/{id}", produces = {"application/json", "application/xml"})
    public ResponseEntity<Compte> getCompteById(@PathVariable Long id) {
        return compteRepository.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());             // 200 ou 404
    }

    @PostMapping(value = "/comptes", consumes = {...}, produces = {...})
    public ResponseEntity<Compte> createCompte(@RequestBody Compte compte) {
        Compte saved = compteRepository.save(compte);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);            // 201 + Location
    }
}
```

## Étapes réalisées
1. Création du projet (Web, JPA, H2, Lombok).
2. Configuration de H2 (`jdbc:h2:mem:banque`, console activée, `ddl-auto=update`).
3. Écriture de l'entité `Compte`, de l'enum `TypeCompte`, du `CompteRepository` et du `CommandLineRunner`.
4. **`@RestController`** : `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable` et `@RequestBody`. Les réponses sont des `ResponseEntity` (200, 201, 404).
5. **Swagger** : il suffit d'ajouter `springdoc-openapi-starter-webmvc-ui`. La documentation est générée automatiquement sur `/swagger-ui.html` et `/v3/api-docs`.
6. **XML** : la dépendance `jackson-dataformat-xml` et les attributs `produces` / `consumes` des mappings suffisent. Spring choisit `MappingJackson2XmlHttpMessageConverter` d'après `Accept` et `Content-Type`.
7. **Gestion des exceptions** (point de l'étape 12) : un `@RestControllerAdvice` transforme un corps illisible en **400** avec un message clair.

**Adaptations :**
- springdoc **2.6.0**, car la version 2.1.0 de l'énoncé n'est pas compatible avec Spring Boot 3.3 ;
- `jakarta.persistence` au lieu de `javax.persistence` ;
- `@CrossOrigin` ajouté pour le TP9.

## Captures d'écran
Swagger UI généré automatiquement (5 opérations du `compte-controller` et le schéma `Compte`) :
![swagger](screenshots/01-swagger-ui.jpg)

« Try it out » → **Execute** sur `GET /banque/comptes` avec `accept: application/xml`. On voit la réponse 200, le corps XML (`<List><item>…`) et les en-têtes :
![swagger-exec](screenshots/02-swagger-execute-get-xml.jpg)

Tests réels depuis Chrome :
- `GET` en JSON et en XML ;
- `POST` → **201 Created**, avec l'en-tête `Location: http://localhost:8086/banque/comptes/4` :

![t1](screenshots/03-get-json-xml-post-201.jpg)

- `POST` en XML → 201 ;
- `PUT` en JSON et en XML ;
- `DELETE` → 200 :

![t2](screenshots/04-post-xml-put-json-xml-delete.jpg)

- `GET` du compte supprimé → **404** ;
- `POST` d'un corps invalide (type `INCONNU`) → **400**, message produit par le `@RestControllerAdvice` ;
- liste finale :

![t3](screenshots/05-404-400-liste-finale.jpg)

## Résumé pour le QCM
- **`@RestController` = `@Controller` + `@ResponseBody`** : la valeur de retour est écrite directement dans le corps de la réponse, en JSON ou en XML.
- **Mappings :**
  - `@RequestMapping` : chemin de base ;
  - `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` : un verbe HTTP chacun ;
  - `@PathVariable` : `/comptes/{id}` ;
  - `@RequestParam` : `?x=` ;
  - `@RequestBody` : corps de la requête converti en objet.
- **`ResponseEntity<T>`** permet de maîtriser le **code HTTP**, les **en-têtes** et le **corps** de la réponse :
  - `ok()` → 200 ;
  - `created(uri)` → 201 + `Location` ;
  - `notFound()` → 404 ;
  - `noContent()` → 204.
- **Négociation de contenu** : `produces` est comparé à l'en-tête `Accept`, et `consumes` à l'en-tête `Content-Type`. Le JSON passe par Jackson, le XML par `jackson-dataformat-xml`. Une liste devient `<List><item>…</item></List>`.
- **Swagger / OpenAPI** (springdoc) : la documentation est générée **à partir du code**. Swagger UI sert à tester, `/v3/api-docs` donne le JSON OpenAPI 3.
- **`@RestControllerAdvice` + `@ExceptionHandler`** centralisent la gestion des erreurs.
- **CORS** : `@CrossOrigin` autorise un front-end hébergé sur une autre origine (ici React sur le port 3000) à appeler l'API.
- **Différences avec Jersey (TP7)** : Spring MVC utilise ses propres annotations et s'intègre plus facilement à Spring (exceptions, validation, Swagger, Actuator). JAX-RS est un **standard** portable.
