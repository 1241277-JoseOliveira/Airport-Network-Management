# Project AIControl

## 1. Description of the Project

*Sistema de gestão e simulação de controlo de tráfego aéreo desenvolvido para a startup AlSafe, no âmbito do projeto integrador do 4º Semestre de LEI.*

## 2. Planning and Technical Documentation

[Planning and Technical Documentation](docs/readme.md)

## 3. How to Build

*Para compilar o código, correr os testes unitários (com verificação de cobertura) e gerar as aplicações, utilize os scripts disponibilizados na pasta `eapli.base`.

Num terminal Unix/Linux, navegue até à pasta `eapli.base` e execute os seguintes comandos:

```bash
chmod +x *.sh
./build-all.sh*
```
## 4. How to Execute Tests

Para executar os testes unitários e verificar a cobertura do código (JaCoCo), deve utilizar o Maven.
Num terminal, navegue até à pasta `eapli.base` e execute o seguinte comando:

```bash
mvn clean test jacoco:report
```

## 5. How to Run

Após a compilação com sucesso (utilizando o script ./build-all.sh), pode iniciar as diferentes aplicações do sistema usando os respetivos scripts localizados na pasta `eapli.base`:

* Iniciar o Backoffice (Administrador / Operador de Backoffice):

```Bash
./run-backoffice.sh
```
* Iniciar a Aplicação de Utilizador (Utente/Cliente):
```Bash
./run-user.sh
```
* Correr o Bootstrapper (Inicializar dados base na base de dados):
```bash
./run-bootstrap.sh*
```

* Iniciar a Web API (REST + React frontend):
```bash
./run-web.sh          # API em http://localhost:8081
./run-frontend.sh     # UI em http://localhost:5173 (requer npm install em ../frontend)
```

## 6. How to Install/Deploy into Another Machine (or Virtual Machine)

*To Do*

## 7. How to Generate PlantUML Diagrams

To generate plantuml diagrams for documentation execute the script (for the moment, only for linux/unix/macos):

    ./generate-plantuml-diagrams.sh


