import React, { createContext, useContext, useEffect, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { useAuth } from './AuthContext';

const WebSocketContext = createContext();

export const WebSocketProvider = ({ children }) => {
  const { user, isAuthenticated } = useAuth();
  const [stompClient, setStompClient] = useState(null);
  const [connected, setConnected] = useState(false);
  const [messages, setMessages] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [onlineUsers, setOnlineUsers] = useState([]);
  const clientRef = useRef(null);

  useEffect(() => {
    if (isAuthenticated && user && !connected) {
      connect();
    } else if (!isAuthenticated && connected) {
      disconnect();
    }

    return () => {
      if (clientRef.current) {
        disconnect();
      }
    };
  }, [isAuthenticated, user, connected]);

  const connect = () => {
    const socket = new SockJS('http://localhost:8081/ws');
    const client = new Client({
      webSocketFactory: () => socket,
      connectHeaders: {
        Authorization: `Bearer ${localStorage.getItem('token')}`
      },
      debug: (str) => {
        console.log('WebSocket Debug:', str);
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    client.onConnect = (frame) => {
      console.log('WebSocket conectado:', frame);
      setConnected(true);
      setStompClient(client);
      clientRef.current = client;

      // Inscrever-se para receber mensagens privadas
      client.subscribe(`/user/queue/messages`, (message) => {
        const newMessage = JSON.parse(message.body);
        setMessages(prev => [...prev, newMessage]);
        
        // Tocar som ou mostrar notificação
        playNotificationSound();
      });

      // Inscrever-se para receber notificações
      client.subscribe(`/user/queue/notifications`, (notification) => {
        const newNotification = JSON.parse(notification.body);
        setNotifications(prev => [newNotification, ...prev]);
        
        // Mostrar toast notification
        showToastNotification(newNotification);
      });

      // Inscrever-se para status de usuários
      client.subscribe('/topic/user-status', (statusMessage) => {
        const statusData = JSON.parse(statusMessage.body);
        updateUserStatus(statusData);
      });

      // Inscrever-se para indicador de digitação
      client.subscribe(`/user/queue/typing`, (typingMessage) => {
        const typingData = JSON.parse(typingMessage.body);
        handleTypingIndicator(typingData);
      });

      // Notificar que o usuário se conectou
      client.publish({
        destination: '/app/chat.addUser',
        body: JSON.stringify({
          sender: user.username,
          type: 'JOIN'
        })
      });
    };

    client.onStompError = (frame) => {
      console.error('WebSocket erro:', frame.headers['message']);
      setConnected(false);
    };

    client.onDisconnect = () => {
      console.log('WebSocket desconectado');
      setConnected(false);
      setStompClient(null);
    };

    client.activate();
  };

  const disconnect = () => {
    if (clientRef.current) {
      clientRef.current.deactivate();
      clientRef.current = null;
      setStompClient(null);
      setConnected(false);
    }
  };

  const sendMessage = (receiverId, content) => {
    if (stompClient && connected) {
      const messagePayload = {
        receiverId,
        content,
        sender: user.username
      };

      stompClient.publish({
        destination: '/app/chat.sendMessage',
        body: JSON.stringify(messagePayload)
      });
    }
  };

  const sendTypingIndicator = (receiverId, isTyping) => {
    if (stompClient && connected) {
      stompClient.publish({
        destination: '/app/typing',
        body: JSON.stringify({
          receiverId,
          isTyping
        })
      });
    }
  };

  const updateUserStatus = (statusData) => {
    setOnlineUsers(prev => {
      const updated = [...prev];
      const userIndex = updated.findIndex(u => u.username === statusData.username);
      
      if (statusData.status === 'online') {
        if (userIndex === -1) {
          updated.push({ username: statusData.username, status: 'online' });
        } else {
          updated[userIndex].status = 'online';
        }
      } else if (statusData.status === 'offline') {
        if (userIndex !== -1) {
          updated.splice(userIndex, 1);
        }
      }
      
      return updated;
    });
  };

  const handleTypingIndicator = (typingData) => {
    // Implementar indicador de digitação na UI
    console.log('Typing indicator:', typingData);
  };

  const playNotificationSound = () => {
    // Implementar som de notificação
    try {
      const audio = new Audio('/notification.mp3');
      audio.play().catch(e => console.log('Não foi possível tocar som:', e));
    } catch (e) {
      console.log('Som de notificação não disponível');
    }
  };

  const showToastNotification = (notification) => {
    // Usar react-toastify ou implementar toast personalizado
    console.log('Nova notificação:', notification);
  };

  const value = {
    connected,
    messages,
    notifications,
    onlineUsers,
    sendMessage,
    sendTypingIndicator,
    setMessages,
    setNotifications
  };

  return (
    <WebSocketContext.Provider value={value}>
      {children}
    </WebSocketContext.Provider>
  );
};

export const useWebSocket = () => {
  const context = useContext(WebSocketContext);
  if (!context) {
    throw new Error('useWebSocket deve ser usado dentro de WebSocketProvider');
  }
  return context;
};

export default WebSocketContext;