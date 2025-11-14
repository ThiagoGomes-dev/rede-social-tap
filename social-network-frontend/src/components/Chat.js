import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useWebSocket } from '../contexts/WebSocketContext';
import axios from 'axios';
import { toast } from 'react-toastify';
import LoadingSpinner from './LoadingSpinner';
import './Chat.css';

const Chat = () => {
  const { userId } = useParams();
  const { user } = useAuth();
  const { connected, sendMessage } = useWebSocket();
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [conversations, setConversations] = useState([]);
  const [selectedUser, setSelectedUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchConversations();
    if (userId) {
      selectUser(userId);
    }
  }, [userId]);

  const fetchConversations = async () => {
    try {
      const response = await axios.get('/chat/conversations');
      setConversations(response.data);
    } catch (error) {
      console.error('Erro ao carregar conversas:', error);
    } finally {
      setLoading(false);
    }
  };

  const selectUser = async (id) => {
    try {
      const userResponse = await axios.get(`/users/${id}`);
      setSelectedUser(userResponse.data);
      
      const messagesResponse = await axios.get(`/chat/conversation/${id}`);
      setMessages(messagesResponse.data);
    } catch (error) {
      console.error('Erro ao carregar conversa:', error);
      toast.error('Erro ao carregar conversa');
    }
  };

  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!newMessage.trim() || !selectedUser) {
      return;
    }

    console.log('Enviando mensagem para:', selectedUser.id);
    console.log('Conteúdo:', newMessage);
    console.log('URL:', `/chat/send/${selectedUser.id}`);

    try {
      // Enviar via API REST (corrigir endpoint e payload)
      const response = await axios.post(`/chat/send/${selectedUser.id}`, {
        content: newMessage
      });

      console.log('Resposta do servidor:', response.data);

      // Usar a mensagem retornada pelo servidor
      const serverMessage = response.data;
      setMessages(prev => [...prev, serverMessage]);
      setNewMessage('');
      
      toast.success('Mensagem enviada com sucesso!');
      
      // Enviar via WebSocket se conectado (opcional)
      if (connected) {
        sendMessage(`/app/chat/${selectedUser.id}`, serverMessage);
      }
      
    } catch (error) {
      console.error('Erro detalhado ao enviar mensagem:', error);
      console.error('Status:', error.response?.status);
      console.error('Data:', error.response?.data);
      console.error('Headers:', error.response?.headers);
      toast.error(`Erro ao enviar mensagem: ${error.response?.data?.message || error.message}`);
    }
  };

  if (loading) {
    return <LoadingSpinner />;
  }

  return (
    <div className="chat-container">
      <div className="chat-sidebar">
        <div className="chat-header">
          <h2>💬 Conversas</h2>
          <div className="connection-status">
            <span className={`status-dot ${connected ? 'online' : 'offline'}`}></span>
            {connected ? 'Online' : 'Offline'}
          </div>
        </div>

        <div className="conversations-list">
          {conversations.length === 0 ? (
            <div className="no-conversations">
              <p>Nenhuma conversa ainda</p>
              <small>Vá para Buscar para encontrar amigos</small>
            </div>
          ) : (
            conversations.map(conv => (
              <div
                key={conv.id}
                className={`conversation-item ${selectedUser?.id === conv.id ? 'active' : ''}`}
                onClick={() => selectUser(conv.id)}
              >
                <div className="user-avatar">
                  {conv.fotoPerfil ? (
                    <img src={conv.fotoPerfil} alt={conv.nome} />
                  ) : (
                    <span>{conv.nome?.charAt(0).toUpperCase()}</span>
                  )}
                </div>
                <div className="conversation-info">
                  <h4>{conv.nome}</h4>
                  <p>Última mensagem...</p>
                </div>
                <div className="conversation-meta">
                  <small>Agora</small>
                  {conv.unreadCount > 0 && (
                    <span className="unread-count">{conv.unreadCount}</span>
                  )}
                </div>
              </div>
            ))
          )}
        </div>
      </div>

      <div className="chat-main">
        {!selectedUser ? (
          <div className="no-chat-selected">
            <div className="empty-state">
              <span className="empty-icon">💬</span>
              <h3>Selecione uma conversa</h3>
              <p>Escolha uma conversa da lista ou inicie uma nova</p>
            </div>
          </div>
        ) : (
          <>
            <div className="chat-header">
              <div className="chat-user">
                <div className="user-avatar">
                  {selectedUser.fotoPerfil ? (
                    <img src={selectedUser.fotoPerfil} alt={selectedUser.nome} />
                  ) : (
                    <span>{selectedUser.nome?.charAt(0).toUpperCase()}</span>
                  )}
                </div>
                <div className="user-info">
                  <h3>{selectedUser.nome}</h3>
                  <span className="user-status">Online</span>
                </div>
              </div>
            </div>

            <div className="messages-container">
              {messages.length === 0 ? (
                <div className="no-messages">
                  <p>Nenhuma mensagem ainda</p>
                  <small>Envie a primeira mensagem para {selectedUser.nome}</small>
                </div>
              ) : (
                messages.map((message, index) => (
                  <div
                    key={index}
                    className={`message ${message.sender?.id === user?.id ? 'sent' : 'received'}`}
                  >
                    <div className="message-content">
                      <p>{message.content}</p>
                    </div>
                    <div className="message-time">
                      {new Date(message.timestamp).toLocaleTimeString()}
                    </div>
                  </div>
                ))
              )}
            </div>

            <form className="message-form" onSubmit={handleSendMessage}>
              <div className="message-input-container">
                <input
                  type="text"
                  value={newMessage}
                  onChange={(e) => setNewMessage(e.target.value)}
                  placeholder={`Enviar mensagem para ${selectedUser.nome}...`}
                  className="message-input"
                />
                <button
                  type="submit"
                  className="send-button"
                  disabled={!newMessage.trim()}
                >
                  📤
                </button>
              </div>
            </form>
          </>
        )}
      </div>
    </div>
  );
};

export default Chat;