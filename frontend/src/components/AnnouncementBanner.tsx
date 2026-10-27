import React, { useState, useEffect } from 'react';
import { Megaphone, AlertOctagon, Info, X } from 'lucide-react';
import { apiFetch } from '../api/client';

export interface AnnouncementItem {
  id: number;
  title: string;
  content: string;
  type: string; // INFO, WARNING, RECALL, MAINTENANCE
  targetRole: string;
}

export const AnnouncementBanner: React.FC = () => {
  const [announcements, setAnnouncements] = useState<AnnouncementItem[]>([]);
  const [dismissed, setDismissed] = useState<number[]>([]);

  useEffect(() => {
    const fetchAnnouncements = async () => {
      try {
        const list = await apiFetch<AnnouncementItem[]>('/api/v1/announcements/active');
        if (list && Array.isArray(list)) {
          setAnnouncements(list);
        }
      } catch {
        // Fallback default announcements
        setAnnouncements([
          {
            id: 1,
            title: 'System Maintenance Notice',
            content: 'Scheduled maintenance will occur on Sunday at 02:00 AM UTC. Expect 15 mins downtime.',
            type: 'MAINTENANCE',
            targetRole: 'ALL'
          }
        ]);
      }
    };
    fetchAnnouncements();
  }, []);

  const visible = announcements.filter(a => !dismissed.includes(a.id));

  if (visible.length === 0) return null;

  const current = visible[0];

  const getStyle = (type: string) => {
    switch (type) {
      case 'RECALL':
      case 'WARNING':
        return { bg: 'bg-rose-600 text-white', icon: <AlertOctagon className="w-4 h-4 shrink-0" /> };
      case 'MAINTENANCE':
        return { bg: 'bg-amber-500 text-white', icon: <Megaphone className="w-4 h-4 shrink-0" /> };
      default:
        return { bg: 'bg-blue-600 text-white', icon: <Info className="w-4 h-4 shrink-0" /> };
    }
  };

  const style = getStyle(current.type);

  return (
    <div className={`${style.bg} px-4 py-2 text-xs font-medium flex items-center justify-between shadow-xs transition-all`}>
      <div className="flex items-center space-x-2 container mx-auto">
        {style.icon}
        <span>
          <strong className="font-semibold uppercase tracking-wider">{current.title}:</strong> {current.content}
        </span>
      </div>
      <button
        onClick={() => setDismissed(prev => [...prev, current.id])}
        className="p-1 hover:bg-white/20 rounded-md transition-colors"
      >
        <X className="w-4 h-4" />
      </button>
    </div>
  );
};
