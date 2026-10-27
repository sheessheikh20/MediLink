import React, { useState, useEffect } from 'react';
import { Bell, X, Check, CheckCheck, Loader2, Info, AlertTriangle, Calendar, Tag } from 'lucide-react';
import { apiFetch } from '../api/client';

export interface NotificationItem {
  id: number;
  title: string;
  message: string;
  type: string; // INFO, ALERT, BOOKING, PROMO
  isRead: boolean;
  createdAt: string;
}

export const NotificationDrawer: React.FC = () => {
  const [isOpen, setIsOpen] = useState(false);
  const [notifications, setNotifications] = useState<NotificationItem[]>([]);
  const [unreadCount, setUnreadCount] = useState<number>(0);
  const [loading, setLoading] = useState(false);

  const fetchUnreadCount = async () => {
    try {
      const count = await apiFetch<number>('/api/v1/notifications/unread-count');
      if (typeof count === 'number') {
        setUnreadCount(count);
      }
    } catch {
      // Ignore if unauthorized
    }
  };

  const fetchNotifications = async () => {
    setLoading(true);
    try {
      const list = await apiFetch<NotificationItem[]>('/api/v1/notifications');
      if (list && Array.isArray(list)) {
        setNotifications(list);
      }
    } catch {
      // Mock fallback data for demonstration
      setNotifications([
        {
          id: 101,
          title: 'Order Delivered #1042',
          message: 'Your medicine package has been delivered successfully by Agent Alex.',
          type: 'INFO',
          isRead: false,
          createdAt: new Date().toISOString()
        },
        {
          id: 102,
          title: 'Appointment Reminder',
          message: 'Dr. Smith consultation scheduled for 02:00 PM today.',
          type: 'BOOKING',
          isRead: false,
          createdAt: new Date(Date.now() - 3600000 * 2).toISOString()
        },
        {
          id: 103,
          title: 'Low Stock Alert - Amoxicillin 500mg',
          message: 'Inventory level dropped below 15 units. Please reorder from supplier.',
          type: 'ALERT',
          isRead: true,
          createdAt: new Date(Date.now() - 3600000 * 24).toISOString()
        }
      ]);
      setUnreadCount(2);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUnreadCount();
    const interval = setInterval(fetchUnreadCount, 30000);
    return () => clearInterval(interval);
  }, []);

  const handleOpen = () => {
    setIsOpen(true);
    fetchNotifications();
  };

  const handleMarkAsRead = async (id: number) => {
    try {
      await apiFetch(`/api/v1/notifications/${id}/read`, { method: 'PUT' });
      setNotifications(prev => prev.map(n => n.id === id ? { ...n, isRead: true } : n));
      setUnreadCount(prev => Math.max(0, prev - 1));
    } catch {
      setNotifications(prev => prev.map(n => n.id === id ? { ...n, isRead: true } : n));
      setUnreadCount(prev => Math.max(0, prev - 1));
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await apiFetch('/api/v1/notifications/mark-all-read', { method: 'PUT' });
      setNotifications(prev => prev.map(n => ({ ...n, isRead: true })));
      setUnreadCount(0);
    } catch {
      setNotifications(prev => prev.map(n => ({ ...n, isRead: true })));
      setUnreadCount(0);
    }
  };

  const getTypeIcon = (type: string) => {
    switch (type) {
      case 'ALERT':
        return <AlertTriangle className="w-4 h-4 text-amber-500" />;
      case 'BOOKING':
        return <Calendar className="w-4 h-4 text-blue-500" />;
      case 'PROMO':
        return <Tag className="w-4 h-4 text-purple-500" />;
      default:
        return <Info className="w-4 h-4 text-emerald-500" />;
    }
  };

  return (
    <>
      <button
        onClick={handleOpen}
        className="relative p-2 text-slate-600 hover:text-slate-900 rounded-full hover:bg-slate-100 transition-colors focus:outline-none"
        title="Notifications"
      >
        <Bell className="w-5 h-5" />
        {unreadCount > 0 && (
          <span className="absolute top-1 right-1 flex items-center justify-center w-4 h-4 bg-rose-500 text-white text-[10px] font-bold rounded-full animate-pulse">
            {unreadCount > 9 ? '9+' : unreadCount}
          </span>
        )}
      </button>

      {isOpen && (
        <div className="fixed inset-0 z-50 overflow-hidden bg-slate-900/40 backdrop-blur-xs flex justify-end transition-opacity">
          <div className="w-full max-w-md bg-white h-full shadow-2xl flex flex-col transform transition-transform">
            <div className="p-4 border-b border-slate-100 flex items-center justify-between bg-slate-50/80">
              <div className="flex items-center space-x-2">
                <Bell className="w-5 h-5 text-blue-600" />
                <h3 className="font-semibold text-slate-800">Notifications</h3>
                {unreadCount > 0 && (
                  <span className="px-2 py-0.5 text-xs font-semibold bg-blue-100 text-blue-700 rounded-full">
                    {unreadCount} unread
                  </span>
                )}
              </div>
              <div className="flex items-center space-x-2">
                {unreadCount > 0 && (
                  <button
                    onClick={handleMarkAllRead}
                    className="text-xs text-blue-600 hover:text-blue-800 font-medium flex items-center space-x-1"
                  >
                    <CheckCheck className="w-3.5 h-3.5" />
                    <span>Mark all read</span>
                  </button>
                )}
                <button
                  onClick={() => setIsOpen(false)}
                  className="p-1 text-slate-400 hover:text-slate-600 rounded-lg hover:bg-slate-200/50"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>
            </div>

            <div className="flex-1 overflow-y-auto p-4 space-y-3">
              {loading ? (
                <div className="flex justify-center items-center py-12">
                  <Loader2 className="w-6 h-6 animate-spin text-blue-600" />
                </div>
              ) : notifications.length === 0 ? (
                <div className="text-center py-12 text-slate-400">
                  <Bell className="w-10 h-10 mx-auto mb-2 opacity-30" />
                  <p className="text-sm">No notifications available</p>
                </div>
              ) : (
                notifications.map(item => (
                  <div
                    key={item.id}
                    className={`p-3.5 rounded-xl border transition-all ${
                      item.isRead
                        ? 'bg-slate-50/50 border-slate-100 opacity-75'
                        : 'bg-white border-blue-100 shadow-xs ring-1 ring-blue-50'
                    }`}
                  >
                    <div className="flex items-start justify-between">
                      <div className="flex items-center space-x-2">
                        {getTypeIcon(item.type)}
                        <h4 className="font-semibold text-xs text-slate-800">{item.title}</h4>
                      </div>
                      {!item.isRead && (
                        <button
                          onClick={() => handleMarkAsRead(item.id)}
                          className="text-slate-400 hover:text-blue-600 p-0.5"
                          title="Mark as read"
                        >
                          <Check className="w-3.5 h-3.5" />
                        </button>
                      )}
                    </div>
                    <p className="text-xs text-slate-600 mt-1.5 leading-relaxed">{item.message}</p>
                    <span className="text-[10px] text-slate-400 mt-2 block">
                      {new Date(item.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>
                ))
              )}
            </div>
          </div>
        </div>
      )}
    </>
  );
};
