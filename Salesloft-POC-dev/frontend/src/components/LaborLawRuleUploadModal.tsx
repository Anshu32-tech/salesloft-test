import { useState } from 'react';
import { uploadLaborLawRules } from '../api/laborLawRuleApi';
import { LaborLawRuleUploadResponse } from '../types/laborLawRule.types';

interface LaborLawRuleUploadModalProps {
  isOpen: boolean;
  onClose: () => void;
  onUploadComplete: () => void;
}

function LaborLawRuleUploadModal({ isOpen, onClose, onUploadComplete }: LaborLawRuleUploadModalProps) {
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [isUploading, setIsUploading] = useState(false);
  const [uploadResult, setUploadResult] = useState<LaborLawRuleUploadResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0] || null;
    setSelectedFile(file);
    setUploadResult(null);
    setError(null);
  };

  const handleUpload = async () => {
    if (!selectedFile) {
      setError('Please select a file to upload');
      return;
    }

    setIsUploading(true);
    setError(null);
    setUploadResult(null);

    try {
      const result = await uploadLaborLawRules(selectedFile);
      setUploadResult(result);
      
      if (result.uploadedCount > 0) {
        setTimeout(() => {
          onUploadComplete();
          handleClose();
        }, 2000);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Upload failed. Please try again.');
    } finally {
      setIsUploading(false);
    }
  };

  const handleClose = () => {
    setSelectedFile(null);
    setUploadResult(null);
    setError(null);
    onClose();
  };

  return (
    <div style={styles.overlay} role="dialog" aria-modal="true" aria-labelledby="upload-modal-title">
      <div style={styles.modal}>
        <div style={styles.header}>
          <h2 id="upload-modal-title" style={styles.title}>
            Upload Labor Law Rules
          </h2>
          <button
            onClick={handleClose}
            style={styles.closeButton}
            aria-label="Close upload modal"
            disabled={isUploading}
          >
            ✕
          </button>
        </div>

        <div style={styles.content}>
          <div style={styles.notice}>
            <p style={styles.noticeText}>
              <strong>Note:</strong> The bulk upload file schema is currently To Be Defined. 
              This feature will be fully implemented once the file format is finalized.
            </p>
          </div>

          <div style={styles.fileInputGroup}>
            <label htmlFor="file-upload" style={styles.label}>
              Select File
            </label>
            <input
              id="file-upload"
              type="file"
              onChange={handleFileChange}
              accept=".csv,.xlsx,.xls"
              style={styles.fileInput}
              disabled={isUploading}
            />
            {selectedFile && (
              <p style={styles.fileName}>Selected: {selectedFile.name}</p>
            )}
          </div>

          {error && (
            <div style={styles.errorBox} role="alert">
              <p style={styles.errorText}>{error}</p>
            </div>
          )}

          {uploadResult && (
            <div style={styles.resultBox} role="status">
              <p style={styles.resultText}>
                <strong>Upload Complete:</strong>
              </p>
              <p style={styles.resultText}>
                Uploaded: {uploadResult.uploadedCount} | Failed: {uploadResult.failedCount}
              </p>
              {uploadResult.errors.length > 0 && (
                <div style={styles.errorList}>
                  <p style={styles.errorListTitle}>Errors:</p>
                  <ul style={styles.errorListItems}>
                    {uploadResult.errors.slice(0, 5).map((err, idx) => (
                      <li key={idx} style={styles.errorListItem}>
                        Row {err.row}: {err.message}
                      </li>
                    ))}
                    {uploadResult.errors.length > 5 && (
                      <li style={styles.errorListItem}>
                        ... and {uploadResult.errors.length - 5} more errors
                      </li>
                    )}
                  </ul>
                </div>
              )}
            </div>
          )}
        </div>

        <div style={styles.footer}>
          <button
            onClick={handleClose}
            style={styles.cancelButton}
            disabled={isUploading}
          >
            Cancel
          </button>
          <button
            onClick={handleUpload}
            style={styles.uploadButton}
            disabled={!selectedFile || isUploading}
          >
            {isUploading ? 'Uploading...' : 'Upload'}
          </button>
        </div>
      </div>
    </div>
  );
}

const styles = {
  overlay: {
    position: 'fixed' as const,
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
  },
  modal: {
    backgroundColor: 'white',
    borderRadius: '0.5rem',
    boxShadow: '0 10px 25px rgba(0,0,0,0.2)',
    width: '90%',
    maxWidth: '500px',
    maxHeight: '90vh',
    overflow: 'auto',
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '1.5rem',
    borderBottom: '1px solid #E5E7EB',
  },
  title: {
    fontSize: '1.25rem',
    fontWeight: '600' as const,
    color: '#111827',
    margin: 0,
  },
  closeButton: {
    border: 'none',
    backgroundColor: 'transparent',
    fontSize: '1.5rem',
    color: '#6B7280',
    cursor: 'pointer',
    padding: '0.25rem',
  },
  content: {
    padding: '1.5rem',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem',
  },
  notice: {
    padding: '1rem',
    backgroundColor: '#FEF3C7',
    border: '1px solid #FCD34D',
    borderRadius: '0.375rem',
  },
  noticeText: {
    fontSize: '0.875rem',
    color: '#92400E',
    margin: 0,
  },
  fileInputGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem',
  },
  label: {
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#374151',
  },
  fileInput: {
    padding: '0.5rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    fontSize: '0.875rem',
  },
  fileName: {
    fontSize: '0.75rem',
    color: '#6B7280',
    margin: 0,
  },
  errorBox: {
    padding: '1rem',
    backgroundColor: '#FEE2E2',
    border: '1px solid #FCA5A5',
    borderRadius: '0.375rem',
  },
  errorText: {
    fontSize: '0.875rem',
    color: '#991B1B',
    margin: 0,
  },
  resultBox: {
    padding: '1rem',
    backgroundColor: '#D1FAE5',
    border: '1px solid #6EE7B7',
    borderRadius: '0.375rem',
  },
  resultText: {
    fontSize: '0.875rem',
    color: '#065F46',
    margin: '0 0 0.5rem 0',
  },
  errorList: {
    marginTop: '0.5rem',
  },
  errorListTitle: {
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    color: '#065F46',
    margin: '0 0 0.25rem 0',
  },
  errorListItems: {
    margin: 0,
    paddingLeft: '1.25rem',
  },
  errorListItem: {
    fontSize: '0.75rem',
    color: '#065F46',
  },
  footer: {
    display: 'flex',
    justifyContent: 'flex-end',
    gap: '0.75rem',
    padding: '1.5rem',
    borderTop: '1px solid #E5E7EB',
  },
  cancelButton: {
    padding: '0.5rem 1rem',
    border: '1px solid #D1D5DB',
    borderRadius: '0.375rem',
    backgroundColor: 'white',
    color: '#374151',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
  uploadButton: {
    padding: '0.5rem 1rem',
    border: 'none',
    borderRadius: '0.375rem',
    backgroundColor: '#2563EB',
    color: 'white',
    fontSize: '0.875rem',
    fontWeight: '500' as const,
    cursor: 'pointer',
  },
};

export default LaborLawRuleUploadModal;