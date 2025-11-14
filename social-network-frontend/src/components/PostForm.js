import React, { useState } from 'react';
import axios from 'axios';
import { toast } from 'react-toastify';
import './PostForm.css';

const PostForm = ({ onPostCreated }) => {
  const [content, setContent] = useState('');
  const [image, setImage] = useState(null);
  const [imagePreview, setImagePreview] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleImageChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      // Validar tipo de arquivo
      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif'];
      if (!allowedTypes.includes(file.type)) {
        toast.error('Apenas imagens JPEG, PNG e GIF são permitidas');
        return;
      }

      // Validar tamanho (5MB máximo)
      const maxSize = 5 * 1024 * 1024;
      if (file.size > maxSize) {
        toast.error('A imagem deve ter no máximo 5MB');
        return;
      }

      setImage(file);
      
      // Criar preview
      const reader = new FileReader();
      reader.onload = () => {
        setImagePreview(reader.result);
      };
      reader.readAsDataURL(file);
    }
  };

  const removeImage = () => {
    setImage(null);
    setImagePreview(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!content.trim() && !image) {
      toast.error('Escreva algo ou adicione uma imagem');
      return;
    }

    setLoading(true);

    try {
      const formData = new FormData();
      formData.append('conteudo', content);
      
      if (image) {
        formData.append('imagem', image);
      }

      const response = await axios.post('/posts', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      toast.success('Post criado com sucesso!');
      setContent('');
      setImage(null);
      setImagePreview(null);
      
      if (onPostCreated) {
        onPostCreated(response.data);
      }
    } catch (error) {
      console.error('Erro ao criar post:', error);
      toast.error(error.response?.data?.message || 'Erro ao criar post');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="post-form-container">
      <form onSubmit={handleSubmit} className="post-form">
        <div className="form-header">
          <h3>Criar novo post</h3>
        </div>
        
        <div className="form-body">
          <textarea
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="O que você está pensando?"
            className="post-textarea"
            maxLength={500}
            rows={4}
          />
          
          {imagePreview && (
            <div className="image-preview">
              <img src={imagePreview} alt="Preview" />
              <button
                type="button"
                className="remove-image-btn"
                onClick={removeImage}
              >
                ✕
              </button>
            </div>
          )}
          
          <div className="char-count">
            {content.length}/500
          </div>
        </div>
        
        <div className="form-footer">
          <div className="form-actions">
            <label htmlFor="image-upload" className="upload-btn">
              📷 Adicionar imagem
            </label>
            <input
              id="image-upload"
              type="file"
              accept="image/*"
              onChange={handleImageChange}
              style={{ display: 'none' }}
            />
            
            <button
              type="submit"
              disabled={loading || (!content.trim() && !image)}
              className="submit-btn"
            >
              {loading ? '📤 Enviando...' : '✨ Publicar'}
            </button>
          </div>
        </div>
      </form>
    </div>
  );
};

export default PostForm;