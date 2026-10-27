import React, { useState, useRef, useEffect } from 'react';
import { apiFetch } from '../api/client';
import {
  Bot, X, Send, Loader2, Pill, Heart, ChevronDown, Sparkles
} from 'lucide-react';

interface ChatMessage {
  id: number;
  role: 'user' | 'assistant';
  text: string;
  mode: string;
  simulated?: boolean;
  ts: Date;
}

type Mode = 'MEDICINE' | 'GENERAL';

interface ChatResponsePayload {
  reply: string;
  mode: string;
  simulated: boolean;
}

let msgId = 0;

export const AiChatWidget: React.FC = () => {
  const [open, setOpen] = useState(false);
  const [mode, setMode] = useState<Mode>('GENERAL');
  const [input, setInput] = useState('');
  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      id: msgId++,
      role: 'assistant',
      text: "Hello! I'm your MediLink AI Health Assistant 👋\n\nI can help you with:\n- **Medicine Mode** 💊 — Look up medicines, dosage, composition, and details from the MediLink catalog.\n- **Health Mode** 🩺 — Get guidance on symptoms, preventive care, and general wellness tips.\n\nHow can I assist you today?",
      mode: 'GENERAL',
      simulated: true,
      ts: new Date(),
    }
  ]);
  const [loading, setLoading] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (open) {
      setTimeout(() => bottomRef.current?.scrollIntoView({ behavior: 'smooth' }), 50);
    }
  }, [messages, open]);

  const sendMessage = async () => {
    const text = input.trim();
    if (!text || loading) return;

    const userMsg: ChatMessage = { id: msgId++, role: 'user', text, mode, ts: new Date() };
    setMessages(prev => [...prev, userMsg]);
    setInput('');
    setLoading(true);

    try {
      const res = await apiFetch<ChatResponsePayload>('/api/v1/ai/chat', {
        method: 'POST',
        body: JSON.stringify({ message: text, mode }),
      });
      const assistantMsg: ChatMessage = {
        id: msgId++,
        role: 'assistant',
        text: res.reply,
        mode: res.mode,
        simulated: res.simulated,
        ts: new Date(),
      };
      setMessages(prev => [...prev, assistantMsg]);
    } catch (e: any) {
      setMessages(prev => [...prev, {
        id: msgId++,
        role: 'assistant',
        text: 'Sorry, I encountered an error. Please try again in a moment.',
        mode,
        simulated: true,
        ts: new Date(),
      }]);
    } finally {
      setLoading(false);
    }
  };

  const handleKey = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  };

  const formatText = (text: string) => {
    // Very simple markdown-lite renderer
    return text
      .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
      .replace(/### (.+)/g, '<h3 class="text-sm font-bold text-slate-800 mt-2 mb-1">$1</h3>')
      .replace(/#### (.+)/g, '<h4 class="text-xs font-semibold text-slate-700 mt-1">$1</h4>')
      .replace(/---/g, '<hr class="border-slate-200 my-2"/>')
      .replace(/^- (.+)/gm, '<li class="ml-3 list-disc text-xs">$1</li>')
      .replace(/\n/g, '<br/>');
  };

  return (
    <>
      {/* Floating trigger button */}
      <button
        id="ai-chat-trigger"
        onClick={() => setOpen(o => !o)}
        className="fixed bottom-6 right-6 z-50 flex items-center gap-2 px-4 py-3 rounded-full shadow-2xl text-white font-semibold text-sm transition-all hover:scale-105 active:scale-95"
        style={{
          background: 'linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #a855f7 100%)',
          boxShadow: '0 8px 32px rgba(99,102,241,0.4)',
        }}
        aria-label="Toggle AI Health Assistant"
      >
        {open ? <X size={20} /> : <Bot size={20} />}
        <span>{open ? 'Close' : 'AI Assistant'}</span>
        {!open && (
          <span className="absolute -top-1 -right-1 w-4 h-4 bg-emerald-400 rounded-full animate-ping" />
        )}
      </button>

      {/* Chat window */}
      {open && (
        <div
          id="ai-chat-window"
          className="fixed bottom-24 right-6 z-50 flex flex-col rounded-2xl overflow-hidden shadow-2xl"
          style={{
            width: 380,
            height: 560,
            background: 'rgba(255,255,255,0.97)',
            backdropFilter: 'blur(20px)',
            border: '1px solid rgba(99,102,241,0.2)',
            boxShadow: '0 24px 80px rgba(99,102,241,0.25)',
          }}
        >
          {/* Header */}
          <div
            className="flex items-center justify-between px-4 py-3 text-white"
            style={{ background: 'linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%)' }}
          >
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 rounded-full bg-white/20 flex items-center justify-center">
                <Sparkles size={16} />
              </div>
              <div>
                <p className="font-bold text-sm leading-tight">MediLink AI</p>
                <p className="text-xs text-purple-200">Healthcare Assistant</p>
              </div>
            </div>
            <button
              onClick={() => setOpen(false)}
              className="w-7 h-7 flex items-center justify-center rounded-full hover:bg-white/20 transition-colors"
            >
              <ChevronDown size={16} />
            </button>
          </div>

          {/* Mode toggle */}
          <div className="flex border-b border-slate-100 bg-slate-50">
            <button
              id="ai-mode-general"
              onClick={() => setMode('GENERAL')}
              className={`flex-1 flex items-center justify-center gap-1.5 py-2 text-xs font-semibold transition-all ${
                mode === 'GENERAL'
                  ? 'text-purple-700 bg-white border-b-2 border-purple-600'
                  : 'text-slate-500 hover:text-slate-700'
              }`}
            >
              <Heart size={13} />
              Health Assistant
            </button>
            <button
              id="ai-mode-medicine"
              onClick={() => setMode('MEDICINE')}
              className={`flex-1 flex items-center justify-center gap-1.5 py-2 text-xs font-semibold transition-all ${
                mode === 'MEDICINE'
                  ? 'text-purple-700 bg-white border-b-2 border-purple-600'
                  : 'text-slate-500 hover:text-slate-700'
              }`}
            >
              <Pill size={13} />
              Medicine Lookup
            </button>
          </div>

          {/* Mode hint */}
          <div className={`px-3 py-1.5 text-xs flex items-center gap-1.5 ${
            mode === 'MEDICINE'
              ? 'bg-blue-50 text-blue-700'
              : 'bg-purple-50 text-purple-700'
          }`}>
            {mode === 'MEDICINE' ? <Pill size={11} /> : <Heart size={11} />}
            {mode === 'MEDICINE'
              ? 'Ask about any medicine — dosage, composition, side effects.'
              : 'Ask about symptoms, wellness tips, or general health guidance.'}
          </div>

          {/* Messages */}
          <div className="flex-1 overflow-y-auto p-3 space-y-3" style={{ scrollbarWidth: 'thin' }}>
            {messages.map(msg => (
              <div
                key={msg.id}
                className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}
              >
                {msg.role === 'assistant' && (
                  <div className="w-6 h-6 rounded-full flex-shrink-0 mr-1.5 mt-0.5 flex items-center justify-center"
                    style={{ background: 'linear-gradient(135deg,#6366f1,#a855f7)' }}>
                    <Bot size={12} className="text-white" />
                  </div>
                )}
                <div
                  className={`max-w-[82%] rounded-2xl px-3 py-2 text-xs leading-relaxed ${
                    msg.role === 'user'
                      ? 'text-white rounded-tr-sm'
                      : 'bg-slate-100 text-slate-800 rounded-tl-sm'
                  }`}
                  style={msg.role === 'user'
                    ? { background: 'linear-gradient(135deg,#6366f1,#8b5cf6)' }
                    : {}}
                  dangerouslySetInnerHTML={
                    msg.role === 'assistant'
                      ? { __html: formatText(msg.text) }
                      : undefined
                  }
                >
                  {msg.role === 'user' ? msg.text : null}
                </div>
              </div>
            ))}

            {loading && (
              <div className="flex items-center gap-1.5 text-slate-400 text-xs pl-8">
                <Loader2 size={12} className="animate-spin" />
                <span>Thinking...</span>
              </div>
            )}
            <div ref={bottomRef} />
          </div>

          {/* Input area */}
          <div className="border-t border-slate-100 p-3 bg-white">
            <div className="flex gap-2 items-end">
              <textarea
                id="ai-chat-input"
                value={input}
                onChange={e => setInput(e.target.value)}
                onKeyDown={handleKey}
                placeholder={
                  mode === 'MEDICINE'
                    ? 'E.g. What is Paracetamol?'
                    : 'E.g. I have a headache, what should I do?'
                }
                rows={1}
                className="flex-1 resize-none rounded-xl border border-slate-200 px-3 py-2 text-xs focus:outline-none focus:ring-2 focus:ring-purple-400 focus:border-transparent bg-slate-50 leading-relaxed"
                style={{ maxHeight: 80, overflowY: 'auto' }}
              />
              <button
                id="ai-chat-send"
                onClick={sendMessage}
                disabled={loading || !input.trim()}
                className="w-8 h-8 rounded-xl flex-shrink-0 flex items-center justify-center text-white disabled:opacity-40 transition-all hover:scale-105 active:scale-95"
                style={{ background: 'linear-gradient(135deg,#6366f1,#8b5cf6)' }}
              >
                {loading ? <Loader2 size={14} className="animate-spin" /> : <Send size={14} />}
              </button>
            </div>
            <p className="text-center text-slate-400 mt-1.5" style={{ fontSize: 10 }}>
              ⚠️ For informational use only. Not a substitute for medical advice.
            </p>
          </div>
        </div>
      )}
    </>
  );
};

export default AiChatWidget;
