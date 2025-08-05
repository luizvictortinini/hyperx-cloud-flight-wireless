# Driver HyperX Cloud Flight Wireless

## Descrição
Driver Java para o headset HyperX Cloud Flight Wireless com suporte a Windows 10+ e Linux Ubuntu 20.04+.

## Critérios de Aceite Implementados

### ✅ 1. Compatibilidade com Sistema Operacional
- **Windows 10 ou superior**: Implementado com AudioStrategy específico
- **Linux Ubuntu 20.04 ou superior**: Implementado com AudioStrategy específico

### ✅ 2. Compatibilidade com Java
- **Java 11 ou superior**: Configurado no pom.xml (Java 17)

### ✅ 3. Indicadores Visuais
- **Vermelho**: Fone mutado
- **Azul**: Fone desmutado (microfone aberto)
- **Preto**: Fone desconectado fisicamente
- **Amarelo**: Fone desligado (sem energia)

### ✅ 4. Feedback Sonoro
- **Som de confirmação ao mutar**: Tom de 800Hz
- **Som de confirmação ao desmutar**: Tom de 1200Hz

### ✅ 5. Gerenciamento de Saída de Áudio
- **Botão para alternar** entre headset e dispositivo original do sistema
- **Detecção automática** de dispositivos de áudio

### ✅ 6. Arquitetura e Manutenção
- **Pattern Strategy** implementado para Windows/Linux
- **Código modular** e escalável

### ✅ 7. Tolerância a Falhas
- **Sistema não trava** quando headset é removido
- **Reconexão automática** quando headset é reconectado
- **Monitoramento contínuo** a cada 5 segundos

### ✅ 8. Reconhecimento na Inicialização
- **Detecção automática** se headset estiver conectado
- **Ativação imediata** como dispositivo de áudio válido

## Requisitos

### Sistema
- Windows 10+ ou Linux Ubuntu 20.04+
- Java 11 ou superior
- Permissões de administrador (para alteração de dispositivos de áudio)

### Dependências
- purejavahidapi 0.0.3
- Java Sound API (incluída no JDK)

## Instalação e Uso

### 1. Compilar o Projeto
```bash
mvn clean package
```

### 2. Executar o Driver
```bash
java -jar target/hyperx-cloud-flight-wireless-1.0-BETA.jar
```

### 3. Funcionalidades

#### Interface Gráfica
- **Status do Headset**: Mostra se está conectado e ligado
- **Status do Microfone**: Indica se está mutado ou não
- **Saída de Áudio**: Mostra qual dispositivo está ativo
- **Botão de Alternância**: Permite trocar entre headset e sistema

#### Feedback Sonoro
- Ao mutar o microfone: Som de confirmação (800Hz)
- Ao desmutar o microfone: Som de confirmação (1200Hz)

#### Indicadores Visuais
- **Ícone Vermelho**: Microfone mutado
- **Ícone Azul**: Microfone aberto
- **Ícone Amarelo**: Headset desligado
- **Ícone Preto**: Headset desconectado

## Arquitetura

### Pattern Strategy
```
AudioStrategy (Interface)
├── WindowsAudioStrategy
└── LinuxAudioStrategy
```

### Serviços Principais
- `AudioService`: Gerencia áudio e feedback sonoro
- `DeviceDetectionService`: Monitora conexão do headset
- `HidService`: Gerencia comunicação HID
- `UiService`: Interface gráfica

### Tratamento de Falhas
- **Reconexão automática**: Tenta reconectar a cada 5 segundos
- **Graceful degradation**: Sistema continua funcionando sem headset
- **Logs detalhados**: Informações de debug no console

## Troubleshooting

### Problemas Comuns

1. **Headset não é detectado**
   - Verifique se está conectado via USB
   - Execute como administrador
   - Verifique drivers do sistema

2. **Áudio não alterna**
   - Execute como administrador
   - Verifique permissões de áudio
   - Reinicie o driver

3. **Feedback sonoro não funciona**
   - Verifique volume do sistema
   - Verifique se Java Sound API está disponível

## Logs

O driver exibe logs detalhados no console:
- Status de conexão
- Eventos de mute/unmute
- Alterações de áudio
- Erros e exceções

## Desenvolvimento

### Estrutura do Projeto
```
src/main/java/org/luizvictortinini/
├── models/
├── services/
│   └── strategy/
├── listeners/
├── helper/
└── Main.java
```

### Adicionando Novos Recursos
1. Implemente a interface `AudioStrategy` para novos sistemas
2. Adicione novos eventos em `EventEnum`
3. Atualize `HeadsetStatus` para novos campos
4. Teste em ambos os sistemas operacionais

## Licença
Este projeto é um driver experimental para fins educacionais.