import { useState } from 'react';

export function useAlert() {
  const [alert, setAlert] = useState(null);

  const showAlert = (message, type = 'success') => {
    setAlert({ message, type });
  };

  const closeAlert = () => {
    setAlert(null);
  };

  const AlertModal = () => {
    if (!alert) return null;

    const config = {
      success: {
        icon: (
          <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-green-100">
            <svg className="h-10 w-10 text-green-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
            </svg>
          </div>
        ),
        buttonClass: 'bg-green-600 hover:bg-green-700',
        title: '¡Éxito!'
      },
      error: {
        icon: (
          <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-red-100">
            <svg className="h-10 w-10 text-red-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </div>
        ),
        buttonClass: 'bg-red-600 hover:bg-red-700',
        title: 'Error'
      },
      warning: {
        icon: (
          <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-yellow-100">
            <svg className="h-10 w-10 text-yellow-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
          </div>
        ),
        buttonClass: 'bg-yellow-600 hover:bg-yellow-700',
        title: 'Atención'
      },
      info: {
        icon: (
          <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-blue-100">
            <svg className="h-10 w-10 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>
        ),
        buttonClass: 'bg-blue-600 hover:bg-blue-700',
        title: 'Información'
      }
    };

    const currentConfig = config[alert.type] || config.info;

    return (
      <div className="fixed inset-0 z-50 flex items-center justify-center">
        <div className="fixed inset-0 bg-black/50" onClick={closeAlert}></div>
        <div className="relative z-10 w-full max-w-sm mx-4 bg-white rounded-lg shadow-xl p-6 text-center">
          {currentConfig.icon}
          <h3 className="mt-4 text-xl font-semibold text-gray-900">
            {currentConfig.title}
          </h3>
          <p className="mt-2 text-gray-600">
            {alert.message}
          </p>
          <button
            onClick={closeAlert}
            className={`mt-6 w-full px-4 py-2 text-white font-medium rounded-md ${currentConfig.buttonClass} transition-colors`}
          >
            Aceptar
          </button>
        </div>
      </div>
    );
  };

  return { showAlert, AlertModal };
}

// Hook para confirmaciones con Sí/No
export function useConfirm() {
  const [confirm, setConfirm] = useState(null);

  const showConfirm = (message, onConfirm, onCancel = () => {}) => {
    setConfirm({ message, onConfirm, onCancel });
  };

  const handleConfirm = () => {
    if (confirm?.onConfirm) {
      confirm.onConfirm();
    }
    setConfirm(null);
  };

  const handleCancel = () => {
    if (confirm?.onCancel) {
      confirm.onCancel();
    }
    setConfirm(null);
  };

  const ConfirmModal = () => {
    if (!confirm) return null;

    return (
      <div className="fixed inset-0 z-50 flex items-center justify-center">
        <div className="fixed inset-0 bg-black/50" onClick={handleCancel}></div>
        <div className="relative z-10 w-full max-w-sm mx-4 bg-white rounded-lg shadow-xl p-6 text-center">
          <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-blue-100">
            <svg className="h-10 w-10 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.228 9c.549-1.165 2.03-2 3.772-2 2.21 0 4 1.343 4 3 0 1.4-1.278 2.575-3.006 2.907-.542.104-.994.54-.994 1.093m0 3h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>
          <h3 className="mt-4 text-xl font-semibold text-gray-900">
            Confirmar acción
          </h3>
          <p className="mt-2 text-gray-600">
            {confirm.message}
          </p>
          <div className="mt-6 flex gap-3">
            <button
              onClick={handleCancel}
              className="flex-1 px-4 py-2 text-gray-700 font-medium rounded-md border border-gray-300 bg-white hover:bg-gray-50 transition-colors"
            >
              No
            </button>
            <button
              onClick={handleConfirm}
              className="flex-1 px-4 py-2 text-white font-medium rounded-md bg-blue-600 hover:bg-blue-700 transition-colors"
            >
              Sí
            </button>
          </div>
        </div>
      </div>
    );
  };

  return { showConfirm, ConfirmModal };
}
