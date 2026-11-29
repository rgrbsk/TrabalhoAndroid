# Hábitos

Aplicativo Android nativo para controle de hábitos diários: marcar o que foi cumprido no dia,
acompanhar a sequência de dias seguidos e receber um lembrete por hábito.

Funciona **100% offline**, sem back-end e sem cadastro. Os dados ficam no banco SQLite do próprio
aparelho.

## Funcionalidades

- **Cadastro de hábitos** — nome, ícone, cor, dias da semana e lembrete. Ex.: água, leitura, treino.
  Os ícones são do **Material Symbols** (`material-icons-extended`), não emojis: o banco guarda só a
  chave (`agua`, `treino`, …) e a tela resolve o vetor, então trocar a biblioteca não migra dados.
- **Dias da semana** — o hábito pode valer todo dia ou só em alguns (treino seg/qua/sex). A tela
  Hoje mostra apenas os hábitos do dia, e a sequência **pula** os dias em que o hábito não vale:
  o fim de semana não quebra um hábito de segunda a sexta.
- **Marcação diária** — um toque no círculo da lista marca ou desmarca o dia de hoje. No detalhe do
  hábito é possível marcar qualquer dia passado (útil para preencher um dia esquecido).
- **Sequências** — sequência atual, melhor sequência e total de dias cumpridos. A sequência atual
  conta para trás a partir de hoje; se hoje ainda não foi marcado, ela continua valendo até o dia
  virar.
- **Lembrete diário** — horário configurável por hábito, com notificação local. A notificação tem a
  ação **"Já cumpri"**, que marca o dia sem precisar abrir o app. Se o hábito já foi cumprido, a
  notificação daquele dia não é exibida, nem em dia em que o hábito não vale.
- **Lembrete configurável por hábito** — horário, **som** (qualquer toque do aparelho, o padrão do
  sistema ou silencioso), **vibração**, **notificação persistente** (fica fixa na barra até o hábito
  ser marcado) e o tempo do botão **Adiar** (5 a 60 min). Há um botão **Testar lembrete agora**, que
  dispara a notificação na hora com a configuração da tela.
- **Diagnóstico dos lembretes** — se as notificações estiverem bloqueadas, o alarme exato desligado
  ou a economia de bateria ativa, a tela Hoje mostra o aviso e um botão que abre o ajuste certo do
  sistema. É o que impede o app de falhar calado.
- **Contagem para largar um vício** — um hábito pode ser do tipo **"ficar sem"** (fumar, beber,
  apostar). Em vez de marcar o dia, o app conta o tempo desde que você parou, guarda o **recorde** e
  o histórico de recaídas, e mostra **quanto você já economizou** se informar o gasto diário.
  Registrar uma recaída zera a contagem mas preserva o período no histórico — e dá para **desfazer**,
  se o botão foi tocado sem querer.
- **XP, níveis e perfil** — cada dia cumprido vale 10 XP e cada semana inteira de sequência rende 25
  de bônus; dias longe do vício também contam. A barra de XP fica no topo da tela Hoje e leva ao
  perfil, com avatar (ícone + cor), nome, nível e título ("Constante", "Veterano"…).
  O XP é sempre **derivado do histórico**, nunca gravado: desmarcar um dia desfaz o ganho, sem
  números fantasma.
- **Recordes e histórico** — melhor sequência, dias cumpridos, **dias perfeitos** (aqueles em que
  tudo o que estava previsto foi feito), maior tempo sem recair e a lista das recaídas.
- **Estatísticas** — resumo geral (hábitos, melhor sequência, dias cumpridos, taxa dos últimos 30
  dias) e, por hábito, a taxa de conclusão e um **mapa de calor das últimas 12 semanas**.

## Telas

| Tela | O que faz |
|---|---|
| **Hoje** | Saudação pela hora, progresso do dia, os hábitos de hoje com os últimos 7 dias em pontinhos e o check de conclusão (com animação e vibração). |
| **Estatísticas** | Resumo geral e, por hábito, taxa de conclusão e mapa de calor de 12 semanas. |
| **Perfil** | Avatar e nome, nível com barra de XP, recordes e histórico de recaídas. |
| **Novo / Editar hábito** | Nome, ícone, cor, dias da semana e toda a configuração do lembrete (horário, som, vibração, persistente, adiar) com botão de teste. Também exclui o hábito (apaga o histórico). |
| **Detalhe do hábito** | Sequência atual, melhor sequência, total e um calendário do mês onde cada dia pode ser marcado. |

A navegação entre **Hoje**, **Estatísticas** e **Perfil** fica numa barra inferior.

## Stack

- Kotlin 2.0.21, **Jetpack Compose** + Material 3
- Tema **branco, preto e rosa** (`ui/tema/Tema.kt`): fundo branco, texto preto e o rosa como único
  acento — botões, seleção, foco e o mapa de calor. No modo escuro o fundo é preto puro e o rosa
  clareia para manter o contraste. As cores que o usuário escolhe por hábito são tons de rosa e
  neutros, para nada destoar
- **SQLite** (arquivo `habitos.db`) acessado pelo **Room** 2.6.1 com KSP — queries verificadas em
  tempo de compilação, migrations numeradas e esquema exportado em `app/schemas/`
- **AlarmManager** para os lembretes diários (+ `BootReceiver` para reagendar depois de reiniciar o
  aparelho, atualizar o app ou mudar a hora do sistema)
- ViewModel + Flow (`StateFlow`), Navigation Compose
- `minSdk 26` (Android 8), `targetSdk 35`, AGP 8.7.3, Gradle 8.11.1, Java 17

## Como abrir e rodar

### Android Studio

1. Instale o **Android Studio** (Ladybug ou mais novo).
2. `File ▸ Open` e escolha esta pasta (`Habitos`). Espere o Gradle sincronizar.
3. O arquivo `local.properties` já aponta para o SDK em
   `C:\Users\Usuario\AppData\Local\Android\Sdk`. Se o seu SDK estiver em outro lugar, ajuste a
   linha `sdk.dir`.
4. Escolha um emulador (ou conecte o celular com a depuração USB ligada) e clique em **Run ▸ app**.

### Linha de comando

```bash
# gerar o APK de depuração
./gradlew assembleDebug

# rodar os testes de unidade (regras de sequência)
./gradlew testDebugUnitTest

# instalar no aparelho/emulador conectado
./gradlew installDebug
```

No Windows use `gradlew.bat`. O APK sai em `app/build/outputs/apk/debug/app-debug.apk`.

O build precisa de um JDK 17 ou mais novo e do Android SDK com a plataforma 35. Para rodar fora do
Android Studio, aponte `JAVA_HOME` para o JDK e `ANDROID_HOME` para o SDK.

## Permissões

| Permissão | Para quê |
|---|---|
| `POST_NOTIFICATIONS` | Mostrar os lembretes. No **Android 13+** é pedida na primeira abertura; se for negada, o app continua funcionando, só sem notificação. Depois dá para liberar em *Ajustes ▸ Apps ▸ Hábitos ▸ Notificações*. |
| `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` | Disparar o lembrete no horário exato. Se o sistema não permitir alarme exato, o app agenda com uma janela de tolerância de 10 minutos (o lembrete chega, só não no minuto cravado). |
| `RECEIVE_BOOT_COMPLETED` | Reagendar os lembretes depois de reiniciar o aparelho. |
| `VIBRATE` | Vibrar junto com o lembrete, quando o hábito pedir. |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Abrir a tela onde o usuário libera o app da economia de bateria. O app só leva até lá; quem decide é o usuário. |

## Estrutura do código

Separado por camada, de fora para dentro: a interface fala com o ViewModel, o ViewModel com o
repositório, e só o repositório conhece os DAOs.

```
app/src/main/java/com/habitos/app/
├── HabitosApp.kt                  Application: cria banco e repositório
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt         banco SQLite + migrations numeradas (1→…→5)
│   │   ├── HabitoDao.kt
│   │   ├── RegistroDao.kt
│   │   ├── RecaidaDao.kt
│   │   └── entity/                Habito, Registro, Recaida, TipoHabito
│   └── repository/
│       ├── HabitoRepositorio.kt   única porta de entrada para os dados
│       └── PerfilRepositorio.kt   nome e avatar, em DataStore
├── domain/
│   ├── Sequencia.kt               sequências de dias (coberto por testes)
│   ├── Abstinencia.kt             tempo limpo, recorde e economia (idem)
│   └── Xp.kt                      curva de XP e níveis (idem)
├── notificacoes/
│   ├── Canais.kt                  um canal por hábito (som e vibração moram no canal)
│   ├── Notificacoes.kt            monta e dispara a notificação
│   ├── Lembretes.kt               agendamento com AlarmManager
│   ├── Diagnostico.kt             o que o sistema está bloqueando, e como resolver
│   └── receiver/                  Lembrete, Concluir, Adiar, Boot (+ base comum)
└── ui/
    ├── MainActivity.kt            navegação, permissão e avisos
    ├── HabitosViewModel.kt        estado das telas
    ├── componentes/               peças reaproveitadas (Avatar, CartaoDiagnostico)
    ├── tema/                      Tema.kt (cores) e IconesHabito.kt (catálogo de ícones)
    ├── hoje/                      HojeTela
    ├── habito/                    FormHabitoTela, DetalheHabitoTela
    ├── estatisticas/              EstatisticasTela
    └── perfil/                    PerfilTela
```

O modelo é simples de propósito: existe **uma linha em `registro` por hábito por dia cumprido**. A
ausência da linha significa "não cumprido", então marcar e desmarcar é apenas inserir e apagar.

## Quando o lembrete não chega

Quase sempre o motivo está no sistema, não no app. Na ordem:

1. **Teste primeiro.** No cadastro do hábito, com o lembrete ligado, toque em **Testar lembrete
   agora**. Se a notificação aparecer, o app está certo e o problema é horário ou agendamento.
2. **Olhe o aviso na tela Hoje.** Ele aparece sozinho quando algo está bloqueando e leva direto ao
   ajuste: permissão de notificação, alarme exato ou economia de bateria.
3. **Som errado ou mudo?** Som e vibração ficam no *canal* de notificação, e o Android **não** deixa
   um canal existente mudar de configuração. Por isso cada hábito tem o seu canal e, ao trocar o som,
   o app cria um canal novo e apaga o antigo. Se você mexeu no som direto nos Ajustes do Android,
   é esse valor que vale — o app não consegue sobrescrever.
4. **Xiaomi, Oppo, Samsung e afins** têm uma lista própria de restrição de bateria, além da do
   Android. Libere o app por lá também, senão o alarme é adiado por horas.

Os lembretes são reagendados sozinhos depois de reiniciar o aparelho, atualizar o app ou mudar a
hora do sistema.

## Limitações conhecidas

- Dá para escolher os **dias** do hábito, mas não metas por quantidade ("2 de 8 copos") nem
  "3x por semana" sem dizer quais dias.
- O XP não tem conquistas nem medalhas — só nível, título e recordes.
- Não há backup, exportação nem sincronização entre aparelhos.
- Um lembrete por hábito (não dá para lembrar duas vezes no mesmo dia).
- Em fabricantes com economia de bateria agressiva (Xiaomi, Oppo, Samsung), pode ser preciso liberar
  o app na lista de restrição de bateria para o alarme não ser adiado.
