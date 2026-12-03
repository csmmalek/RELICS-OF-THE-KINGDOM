import { Component, ErrorInfo, ReactNode } from 'react';
import { FirestoreErrorInfo } from '../firebase/errorHandler';

interface ErrorBoundaryProps {
  children: ReactNode;
}

interface ErrorBoundaryState {
  hasError: boolean;
  message: string;
  isFirestoreError: boolean;
  operation?: string;
  path?: string | null;
}

export class ErrorBoundary extends Component<ErrorBoundaryProps, ErrorBoundaryState> {
  constructor(props: ErrorBoundaryProps) {
    super(props);
    this.state = {
      hasError: false,
      message: '',
      isFirestoreError: false
    };
  }

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    try {
      const parsed = JSON.parse(error.message) as FirestoreErrorInfo;
      if (parsed && typeof parsed.error === 'string' && parsed.operationType) {
        return {
          hasError: true,
          message: parsed.error,
          isFirestoreError: true,
          operation: parsed.operationType,
          path: parsed.path
        };
      }
    } catch {
      // Not JSON
    }
    return {
      hasError: true,
      message: error.message || 'An unexpected error occurred.',
      isFirestoreError: false
    };
  }

  componentDidCatch(error: Error, info: ErrorInfo): void {
    console.error('Uncaught application error:', error, info);
  }

  private handleReload = () => {
    window.location.reload();
  };

  render(): ReactNode {
    if (!this.state.hasError) {
      return this.props.children;
    }

    return (
      <div className="min-h-screen bg-[#0A1432] text-[#FFF8EB] flex items-center justify-center p-6">
        <div className="max-w-md w-full rounded-3xl border-2 border-[#F2C14E] bg-gradient-to-b from-[#22428D] to-[#10204A] p-6 shadow-2xl text-center">
          <div className="w-16 h-16 mx-auto mb-4 rounded-full bg-gradient-to-b from-[#FF5A6A] to-[#8E1C28] border-2 border-[#F2C14E] flex items-center justify-center text-2xl font-bold">
            !
          </div>
          <h2 className="text-xl font-extrabold text-[#FFE598] mb-2">
            {this.state.isFirestoreError ? 'Royal Vault Access Notice' : 'Kingdom Needs a Quick Reset'}
          </h2>
          <p className="text-sm text-[#C2D1F0] mb-4 leading-relaxed break-words">
            {this.state.isFirestoreError
              ? `Cloud sync encountered a permission or network check (${this.state.operation}${this.state.path ? ` on ${this.state.path}` : ''}): ${this.state.message}`
              : this.state.message}
          </p>
          <button
            type="button"
            onClick={this.handleReload}
            className="w-full py-3 px-5 rounded-2xl border-2 border-[#FFE598] bg-gradient-to-b from-[#58E691] to-[#1B8A49] text-white font-bold shadow-lg active:scale-95 transition-transform cursor-pointer"
          >
            Reload Kingdom
          </button>
        </div>
      </div>
    );
  }
}
