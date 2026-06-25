# Calculadora RMI

Este projeto implementa uma **Calculadora Remota** utilizando **Java RMI** (Remote Method Invocation). O sistema foi projetado para rodar em **duas máquinas diferentes** na mesma rede: uma como **servidor** e outra como **cliente**.

## Operações Suportadas

Além das operações básicas (Adição, Subtração, Multiplicação, Divisão), a calculadora suporta:

| Botão | Operação | Descrição |
|-------|----------|-----------|
| `√`   | Raiz     | `A √ B` → raiz de índice B do número A |
| `^`   | Potência | `A ^ B` → A elevado a B |
| `%`   | Porcentagem | `A % B` → B% de A |
| `Mod` | Módulo   | Resto da divisão inteira de A por B |
| `n!`  | Fatorial | Fatorial do número exibido (0–20) |
| `Dec / Bin / Hex` | Conversão de base | Converte o valor atual entre Decimal, Binário e Hexadecimal |

## Estrutura dos Arquivos

| Arquivo | Descrição |
|---------|-----------|
| `ICalculator.java`      | Interface remota — define os métodos disponíveis |
| `CalculatorImpl.java`   | Implementação dos métodos matemáticos no servidor |
| `CalculatorServer.java` | Servidor RMI — registra o serviço e exibe o IP local |
| `CalculatorClientGUI.java` | Cliente com interface gráfica Swing e tela de conexão |

## Pré-requisitos

- **Java Development Kit (JDK)** versão 17 ou superior
- Os comandos `javac` e `java` devem estar no PATH
- As duas máquinas devem estar na **mesma rede** (Wi-Fi ou cabo)
- A porta **1099** (ou a escolhida) deve estar **aberta no firewall** da máquina servidora

---

## Como Executar em Duas Máquinas

### Passo 1 — Compilar (em qualquer uma das máquinas)

```bash
javac *.java
```

Copie todos os arquivos `.class` (e `.java`) para **ambas** as máquinas.

---

### Passo 2 — Iniciar o Servidor (Máquina A)

```bash
java CalculatorServer
```

Para usar uma porta diferente da padrão (1099):

```bash
java CalculatorServer 2000
```

Você verá uma saída parecida com:

```
=================================================
  Servidor RMI da Calculadora iniciado com sucesso!
=================================================
  IP do servidor  : 192.168.1.105
  Porta RMI       : 1099
  Serviço         : CalculatorService
-------------------------------------------------
  No cliente, informe o IP: 192.168.1.105
  e a porta: 1099
=================================================
  Aguardando conexões...
```

> **Anote o IP exibido** — você vai precisar dele no cliente.

---

### Passo 3 — Iniciar o Cliente (Máquina B)

```bash
java CalculatorClientGUI
```

Uma **tela de conexão** será exibida:

- **IP do Servidor**: digite o IP que apareceu no console do servidor (ex.: `192.168.1.105`)
- **Porta**: mantenha `1099` (ou altere se o servidor usou outra porta)
- Clique em **Conectar**

Após a conexão bem-sucedida, a janela da calculadora abrirá e o título mostrará o endereço conectado.

---

## Executar em uma Única Máquina (Teste Local)

Para testar na mesma máquina, use `localhost` como IP no cliente:

```bash
# Terminal 1
java CalculatorServer

# Terminal 2
java CalculatorClientGUI
# → IP: localhost, Porta: 1099
```

---

## Solução de Problemas

| Problema | Solução |
|----------|---------|
| `Connection refused` | Verifique se o servidor está rodando e a porta não está bloqueada pelo firewall |
| `Unknown host` | Verifique se o IP foi digitado corretamente |
| Fatorial com erro | O fatorial aceita apenas inteiros de 0 a 20 |
| Raiz negativa com índice par | Resultado inválido no conjunto dos reais — a calculadora exibe erro |

### Liberar Porta no Firewall (Windows)

```powershell
netsh advfirewall firewall add rule name="RMI 1099" protocol=TCP dir=in localport=1099 action=allow
```

### Liberar Porta no Firewall (macOS)

No macOS, a porta costuma estar liberada por padrão. Se necessário, vá em: **Preferências do Sistema → Segurança e Privacidade → Firewall → Opções de Firewall** e permita `java`.

---

## Considerações de Design

A interface segue um tema **Dark Mode** minimalista inspirado em calculadoras nativas modernas. A conexão ao servidor é feita em *background thread* (via `SwingWorker`) para manter a interface responsiva durante a tentativa de conexão.
