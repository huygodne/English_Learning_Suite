import React from 'react';
import { useNavigate } from 'react-router-dom';
import TestEditor from '../../components/TestEditor';
import ScenicBackground from '../../components/ScenicBackground';

const CreateTestPage: React.FC = () => {
  const navigate = useNavigate();

  const handleSave = () => {
    navigate('/');
  };

  const handleCancel = () => {
    navigate('/');
  };

  return (
    <div className="relative min-h-screen">
      <ScenicBackground variant="mountain" />
      <div className="relative z-10 container mx-auto px-4 py-8">
        <div className="flex items-center justify-center">
          <TestEditor
            mode="TEACHER"
            onSave={handleSave}
            onCancel={handleCancel}
          />
        </div>
      </div>
    </div>
  );
};

export default CreateTestPage;

