import React from 'react';
import { motion, AnimatePresence } from 'framer-motion';

interface ConfirmDialogProps {
  isOpen: boolean;
  title?: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
  onConfirm: () => void;
  onCancel: () => void;
  type?: 'danger' | 'warning' | 'info';
}

const ConfirmDialog: React.FC<ConfirmDialogProps> = ({
  isOpen,
  title = 'Xác nhận',
  message,
  confirmText = 'Xác nhận',
  cancelText = 'Hủy',
  onConfirm,
  onCancel,
  type = 'info',
}) => {
  const typeStyles = {
    danger: {
      confirmBg: 'bg-red-600 hover:bg-red-700',
      icon: '⚠️',
      iconBg: 'bg-red-100',
    },
    warning: {
      confirmBg: 'bg-orange-600 hover:bg-orange-700',
      icon: '⚠️',
      iconBg: 'bg-orange-100',
    },
    info: {
      confirmBg: 'bg-blue-600 hover:bg-blue-700',
      icon: 'ℹ️',
      iconBg: 'bg-blue-100',
    },
  };

  const styles = typeStyles[type];

  return (
    <AnimatePresence>
      {isOpen && (
        <>
          {/* Backdrop */}
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 bg-black/50 backdrop-blur-sm z-[100]"
            onClick={onCancel}
          />
          
          {/* Dialog */}
          <motion.div
            initial={{ opacity: 0, scale: 0.9, y: 20 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.9, y: 20 }}
            className="fixed inset-0 z-[101] flex items-center justify-center p-4"
            onClick={onCancel}
          >
            <motion.div
              onClick={(e) => e.stopPropagation()}
              className="bg-white rounded-2xl shadow-2xl max-w-md w-full overflow-hidden"
            >
              {/* Header */}
              <div className="px-6 pt-6 pb-4">
                <div className="flex items-center gap-4">
                  <div className={`${styles.iconBg} rounded-full p-3`}>
                    <span className="text-2xl">{styles.icon}</span>
                  </div>
                  <h3 className="text-xl font-bold text-slate-800">{title}</h3>
                </div>
              </div>
              
              {/* Content */}
              <div className="px-6 pb-6">
                <p className="text-slate-600 leading-relaxed">{message}</p>
              </div>
              
              {/* Actions */}
              <div className="px-6 py-4 bg-slate-50 flex gap-3 justify-end">
                <button
                  onClick={onCancel}
                  className="px-5 py-2.5 rounded-lg font-semibold text-slate-700 bg-white border border-slate-300 hover:bg-slate-50 transition-colors"
                >
                  {cancelText}
                </button>
                <button
                  onClick={onConfirm}
                  className={`px-5 py-2.5 rounded-lg font-semibold text-white ${styles.confirmBg} transition-colors shadow-md hover:shadow-lg`}
                >
                  {confirmText}
                </button>
              </div>
            </motion.div>
          </motion.div>
        </>
      )}
    </AnimatePresence>
  );
};

export default ConfirmDialog;

