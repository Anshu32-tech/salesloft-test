import { useState, useRef, ChangeEvent } from 'react';
import { uploadHolidays } from '../api/holidayApi';
import type { UploadError } from '../types/holiday.types';

interface HolidayUploadModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: () => void;
  facilityId: number;
  region: string;
}

function HolidayUploadModal({ isOpen, onClose, onSuccess, facilityId, region }: HolidayUploadModalProps) {
  const [file, setFile] = useState<File | null>(null);
  const [uploading, setUploading] = useState(false);
  const [uploadResult, setUploadResult] = useState<{ uploaded_count: number; failed_count: number; errors: UploadError[] } | null>(null);
  const [error, setError] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  if (!isOpen) return null;

  const handleFileChange = (e: ChangeEvent<HTMLInputElement>) => {
    const selectedFile = e.target.files?.[0];
    setError(null);
    setUploadResult(null);

    if (!selectedFile) {
      setFile(null);
      return;
    }

    if (!selectedFile.name.toLowerCase().endsWith('.csv')) {
      setError('Only CSV files are supported');
      setFile(null);
      return;
    }

    if (selectedFile.size > 10 * 1024 * 1024) {
      setError('File size must not exceed 10MB');
      setFile(null);
      return;
    }

    setFile(selectedFile);
  };

  const handleUpload = async () => {
    if (!file) {
      setError('Please select a file');
      return;
    }

    setUploading(true);
    setError(null);
    setUploadResult(null);

    try {
      const result = await uploadHolidays(file, facilityId, region);
      setUploadResult(result);
      
      if (result.failed_count === 0) {
        setTimeout(() => {
          onSuccess();
          handleClose();
        }, 2000);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Upload failed');
    } finally {
      setUploading(false);
    }
  };

  const handleClose = () => {
    setFile(null);
    setError(null);
    setUploadResult(null);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
    onClose();
  };

  return (
    <div style={styles.overlay} role="dialog" aria-modal="true" aria-labelledby="upload-modal-title">
      <div style={styles.modal}>
        <div style={styles.header}>
          <h2 id="upload-modal-title" style={styles.title}>Upload Holiday Entries</h2>
          <button
            onClick={handleClose}
            style={styles.closeButton}
            aria-label="Close upload modal"
            disabled={uploading}
          >
            ✕
          </button>
        </div>

        <div style={styles.content}>
          <div style={styles.instructions}>
            <p style={styles.instructionText}>
              Upload a CSV file with the following columns: name, date, effective_from, effective_to
            </p>
            <p style={styles.instructionText}>
              Date format: YYYY-MM-DD (ISO 8601)
            </p>
            <p style={styles.instructionText}>
              Maximum file size: 10MB
            </p>
          </div>

          <div style={styles.fileInputGroup}>
            <label htmlFor="file-upload" style={styles.fileLabel}>
              Select CSV File <span style={styles.required} aria-label="required">*</span>
            </label>
            <input
              id="file-upload"
              ref={fileInputRef}
              type="file"
              accept=".csv"
              onChange={handleFileChange}
              style={styles.fileInput}
              disabled={uploading}
              aria-describedby={error ? 'file-error' : undefined}
            />
            {file && (
              <p style={styles.fileName} aria-live="polite">
                Selected: {file.name} ({(file.size / 1024).toFixed(2)} KB)
              </p>
            )}
          </div>

          {error && (
            <div id="file-error" style={styles.errorBox} role="alert">
              ⚠ {error}
            </div>
          )}

          {uploadResult && (
            <div style={styles.resultBox} role="status" aria-live="polite">
              <p style={styles.resultText}>
                ✓ Uploaded: {uploadResult.uploaded_count} | ✗ Failed: {uploadResult.failed_count}
              </p>
              {uploadResult.errors.length > 0 && (
                <div style={styles.errorList}>
                  <p style={styles.errorListTitle}>Errors:</p>
                  <ul style={styles.errorListItems}>
                    {uploadResult.errors.slice(0, 10).map((err, idx) => (
                      <li key={idx} style={styles.errorListItem}>
                        {err.row && `Row ${err.row}: `}
                        {err.field && `${err.field} - `}
                        {err.message}
                      </li>
                    ))}
                    {uploadResult.errors.length > 10 && (
                      <li style={styles.errorListItem}>
                        ... and {uploadResult.errors.length - 10} more errors
                      </li>
                    )}
                  </ul>
                </div>
              )}
            </div>
          )}

          {uploading && (
            <div style={styles.progressBox} role="status" aria-live="polite">
              <p>Uploading...</p>
            </div>
          )}
        </div>

        <div style={styles.footer}>
          <button
            onClick={handleClose}
            style={styles.cancelButton}
            disabled={uploading}
          >
            Cancel
          </button>
          <button
            onClick={handleUpload}
            style={styles.uploadButton}
            disabled={!file || uploading}
            aria-busy={uploading}
          >
            {uploading ? 'Uploading...' : 'Upload'}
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
    borderRadius: '8px',
    boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)',
    width: '90%',
    maxWidth: '600px',
    maxHeight: '90vh',
    overflow: 'auto',
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: '1.5rem',
    borderBottom: '1px solid #e5e7eb',
  },
  title: {
    margin: 0,
    fontSize: '1.25rem',
    fontWeight: 600,
    color: '#111827',
  },
  closeButton: {
    background: 'none',
    border: 'none',
    fontSize: '1.5rem',
    cursor: 'pointer',
    color: '#6b7280',
    padding: '0',
    width: '32px',
    height: '32px',
  },
  content: {
    padding: '1.5rem',
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '1rem',
  },
  instructions: {
    backgroundColor: '#f3f4f6',
    padding: '1rem',
    borderRadius: '4px',
  },
  instructionText: {
    margin: '0.5rem 0',
    fontSize: '14px',
    color: '#374151',
  },
  fileInputGroup: {
    display: 'flex',
    flexDirection: 'column' as const,
    gap: '0.5rem',
  },
  fileLabel: {
    fontSize: '14px',
    fontWeight: 500,
    color: '#374151',
  },
  required: {
    color: '#ef4444',
  },
  fileInput: {
    padding: '8px',
    border: '1px solid #d1d5db',
    borderRadius: '4px',
    fontSize: '14px',
  },
  fileName: {
    fontSize: '12px',
    color: '#6b7280',
    margin: 0,
  },
  errorBox: {
    padding: '12px',
    backgroundColor: '#fee2e2',
    color: '#991b1b',
    borderRadius: '4px',
    fontSize: '14px',
  },
  resultBox: {
    padding: '12px',
    backgroundColor: '#f0fdf4',
    borderRadius: '4px',
  },
  resultText: {
    margin: 0,
    fontSize: '14px',
    fontWeight: 500,
    color: '#166534',
  },
  errorList: {
    marginTop: '0.5rem',
  },
  errorListTitle: {
    margin: '0.5rem 0',
    fontSize: '14px',
    fontWeight: 500,
    color: '#991b1b',
  },
  errorListItems: {
    margin: 0,
    paddingLeft: '1.5rem',
  },
  errorListItem: {
    fontSize: '12px',
    color: '#991b1b',
    marginBottom: '0.25rem',
  },
  progressBox: {
    padding: '12px',
    backgroundColor: '#eff6ff',
    color: '#1e40af',
    borderRadius: '4px',
    textAlign: 'center' as const,
  },
  footer: {
    display: 'flex',
    gap: '1rem',
    justifyContent: 'flex-end',
    padding: '1.5rem',
    borderTop: '1px solid #e5e7eb',
  },
  cancelButton: {
    padding: '8px 16px',
    backgroundColor: '#f3f4f6',
    color: '#374151',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: 500,
  },
  uploadButton: {
    padding: '8px 16px',
    backgroundColor: '#3b82f6',
    color: 'white',
    border: 'none',
    borderRadius: '4px',
    cursor: 'pointer',
    fontSize: '14px',
    fontWeight: 500,
  },
};

export default HolidayUploadModal;