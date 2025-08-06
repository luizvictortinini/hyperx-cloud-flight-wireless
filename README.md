# Driver para HyperX Cloud Flight Wireless

Este é um driver para o fone de ouvido sem fio HyperX Cloud Flight, desenvolvido em Java para funcionar em sistemas Windows e Linux.

## Requisitos do Sistema

### Sistemas Operacionais Compatíveis
- Windows 10 ou superior
- Ubuntu Linux 20.04 ou superior

### Requisitos de Software
- Java 11 ou superior
- Maven (para compilação)

## Funcionalidades

### Indicadores Visuais
- Ícone vermelho: Microfone mutado
- Ícone azul: Microfone aberto (desmutado)
- Ícone amarelo: Fone desligado
- Ícone preto: Fone desconectado

### Feedback Sonoro
- Som de confirmação ao mutar o microfone
- Som de confirmação ao desmutar o microfone

### Gerenciamento de Saída de Áudio
- Botão para alternar a saída de som entre:
  - Fone HyperX Cloud Flight
  - Dispositivo de saída de áudio original do sistema

### Tolerância a Falhas
- Detecção automática de conexão/desconexão do fone
- Reconexão automática quando o fone é reconectado
- Funcionamento contínuo mesmo quando o fone é removido

## Compilação e Execução

### Compilação
```bash
mvn clean package
```

### Execução
```bash
java -jar target/hyperx-cloud-flight-wireless-1.0-BETA.jar
```

## Arquitetura

O projeto utiliza o padrão Strategy para lidar com as diferenças entre os sistemas operacionais Windows e Linux, permitindo uma implementação limpa e escalável.

### Estrutura de Pacotes
- `org.luizvictortinini`: Pacote principal
  - `helper`: Classes auxiliares e constantes
  - `listeners`: Listeners para eventos do fone
  - `models`: Classes de modelo
  - `services`: Serviços da aplicação
    - `os`: Implementações específicas para cada sistema operacional

## Licença

Este projeto é distribuído sob a licença MIT. Veja o arquivo LICENSE para mais detalhes.