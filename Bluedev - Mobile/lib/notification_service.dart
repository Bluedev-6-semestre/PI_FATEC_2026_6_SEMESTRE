import 'dart:async';
import 'dart:io';

import 'package:flutter/foundation.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';

import 'main.dart';

/// Enquanto o app está ligado à API, mantém a conexão de notificações aberta
/// e mostra uma notificação do Android a cada ocorrência de outro usuário.
class NotificationService {
  NotificationService(this.session);

  final Session session;
  final _plugin = FlutterLocalNotificationsPlugin();

  HttpClient? _client;
  StreamSubscription<Map<String, dynamic>>? _subscription;
  Timer? _retry;
  bool _stopped = false;
  bool _pluginReady = false;

  Future<void> start() async {
    await _initPlugin();
    _connect();
  }

  Future<void> _initPlugin() async {
    if (kIsWeb || !Platform.isAndroid) return;
    try {
      await _plugin.initialize(
        settings: const InitializationSettings(
          android: AndroidInitializationSettings('@mipmap/ic_launcher'),
        ),
      );
      await _plugin
          .resolvePlatformSpecificImplementation<
              AndroidFlutterLocalNotificationsPlugin>()
          ?.requestNotificationsPermission();
      _pluginReady = true;
    } catch (error) {
      debugPrint('Notificações do sistema indisponíveis: $error');
    }
  }

  void _connect() {
    if (_stopped) return;
    final client = HttpClient()
      ..connectionTimeout = const Duration(seconds: 8);
    _client = client;
    _subscription = session.api.ocorrenciasRegistradas(client).listen(
          _onOccurrence,
          onError: (Object error) => _reconnect(),
          onDone: _reconnect,
          cancelOnError: true,
        );
  }

  void _reconnect() {
    _client?.close(force: true);
    if (_stopped) return;
    _retry?.cancel();
    _retry = Timer(const Duration(seconds: 5), _connect);
  }

  Future<void> _onOccurrence(Map<String, dynamic> event) async {
    if (_stopped) return;
    // Quem registrou não precisa ser avisado.
    if ('${event['usuarioId']}' == '${session.user['usuario_id']}') return;
    // Atualiza as telas (lista, resumo e sino).
    session.changed();
    if (!_pluginReady) return;
    try {
      await _plugin.show(
        id: int.tryParse('${event['id']}') ?? 0,
        title: 'Nova ocorrência registrada',
        body: '${event['titulo'] ?? ''}',
        notificationDetails: const NotificationDetails(
          android: AndroidNotificationDetails(
            'ocorrencias',
            'Ocorrências',
            channelDescription: 'Avisos de novas ocorrências',
            importance: Importance.high,
            priority: Priority.high,
          ),
        ),
      );
    } catch (error) {
      debugPrint('Falha ao mostrar a notificação: $error');
    }
  }

  void stop() {
    _stopped = true;
    _retry?.cancel();
    // Fechar a conexão pode gerar erro no cancelamento; é esperado.
    _subscription?.cancel().catchError((Object _) {});
    _client?.close(force: true);
  }
}
