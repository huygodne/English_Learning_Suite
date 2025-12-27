import React from 'react';
import { useNavigate } from 'react-router-dom';
import LessonEditor from '../../components/LessonEditor';
import ScenicBackground from '../../components/ScenicBackground';

const CreateLessonPage: React.FC = () => {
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
          <LessonEditor
            mode="TEACHER"
            onSave={handleSave}
            onCancel={handleCancel}
          />
        </div>
      </div>
    </div>
  );
};

export default CreateLessonPage;

