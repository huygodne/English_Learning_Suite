import React, { useMemo } from 'react';
import { motion } from 'framer-motion';

interface SkillData {
  grammar: number;
  vocabulary: number;
  listening: number;
}

interface SkillRadarChartProps {
  data: SkillData;
  loading?: boolean;
  noWrapper?: boolean; // If true, don't render the outer wrapper div
}

const SkillRadarChart: React.FC<SkillRadarChartProps> = ({
  data = { grammar: 75, vocabulary: 82, listening: 68 },
  loading = false,
  noWrapper = false
}) => {
  const maxValue = 100;
  const svgSize = 280;
  const center = svgSize / 2;
  const radius = 100;
  const gridLevels = [25, 50, 75, 100];

  const skills = [
    { name: 'Ngữ pháp', value: data.grammar, color: '#8b5cf6' },
    { name: 'Từ vựng', value: data.vocabulary, color: '#3b82f6' },
    { name: 'Nghe', value: data.listening, color: '#10b981' }
  ];

  const angleStep = (Math.PI * 2) / skills.length;

  const buildPolygon = useMemo(() => {
    return skills
      .map((skill, index) => {
        const angle = index * angleStep - Math.PI / 2;
        const valueRadius = (radius * skill.value) / maxValue;
        const x = center + Math.cos(angle) * valueRadius;
        const y = center + Math.sin(angle) * valueRadius;
        return `${x},${y}`;
      })
      .join(' ');
  }, [skills, angleStep]);

  const gridPolygons = gridLevels.map((level) => {
    const levelRadius = (radius * level) / maxValue;
    const points = skills
      .map((_, index) => {
        const angle = index * angleStep - Math.PI / 2;
        const x = center + Math.cos(angle) * levelRadius;
        const y = center + Math.sin(angle) * levelRadius;
        return `${x},${y}`;
      })
      .join(' ');
    return { level, points };
  });

  const content = (
    <>
      {loading ? (
        <div className="flex items-center justify-center h-64">
          <motion.div
            className="w-16 h-16 border-4 border-primary-200 border-t-primary-600 rounded-full"
            animate={{ rotate: 360 }}
            transition={{ duration: 1, repeat: Infinity, ease: 'linear' }}
          />
        </div>
      ) : (
        <div className="relative">
          <svg viewBox={`0 0 ${svgSize} ${svgSize}`} className="w-full max-w-full overflow-visible">
            <circle cx={center} cy={center} r={radius} fill="none" stroke="#e2e8f0" strokeDasharray="4 4" />
            {gridPolygons.map((grid) => (
              <polygon
                key={grid.level}
                points={grid.points}
                fill="none"
                stroke="#e2e8f0"
                strokeWidth={grid.level === 100 ? 1.5 : 1}
              />
            ))}
            {skills.map((_, index) => {
              const angle = index * angleStep - Math.PI / 2;
              const x = center + Math.cos(angle) * radius;
              const y = center + Math.sin(angle) * radius;
              return (
                <line key={index} x1={center} y1={center} x2={x} y2={y} stroke="#cbd5e1" strokeWidth={1} />
              );
            })}
            <polygon
              points={buildPolygon}
              fill="rgba(79, 70, 229, 0.25)"
              stroke="#4f46e5"
              strokeWidth={2}
            />
            {skills.map((skill, index) => {
              const angle = index * angleStep - Math.PI / 2;
              const valueRadius = (radius * skill.value) / maxValue;
              const x = center + Math.cos(angle) * valueRadius;
              const y = center + Math.sin(angle) * valueRadius;
              return (
                <circle key={skill.name} cx={x} cy={y} r={4} fill={skill.color} stroke="#fff" strokeWidth={1.5} />
              );
            })}
            {/* Grid level labels (25, 50, 75, 100) - placed at left side of top axis to avoid skill label */}
            {gridLevels.map((level) => {
              // Place labels at the top-left (angle = -90 degrees = -Math.PI/2, but offset to left)
              const angle = -Math.PI / 2;
              const levelRadius = (radius * level) / maxValue;
              // Position label to the left of the axis line
              const labelRadius = levelRadius - 5;
              // Use the same offsetX for all numbers to align them vertically
              const offsetX = -18;
              const x = center + Math.cos(angle) * labelRadius + offsetX;
              const y = center + Math.sin(angle) * labelRadius;
              return (
                <text
                  key={`level-${level}`}
                  x={x}
                  y={y}
                  textAnchor="end"
                  dominantBaseline="middle"
                  fill="#94a3b8"
                  fontSize="10"
                  fontWeight={500}
                >
                  {level}
                </text>
              );
            })}
            {/* Skill labels - positioned further out and to the right to avoid grid number labels */}
            {skills.map((skill, index) => {
              const angle = index * angleStep - Math.PI / 2;
              // Increase label radius to move labels further out
              // For the first skill (top), move it even further and to the right to avoid number 100
              const baseLabelRadius = radius + 32;
              const labelRadius = index === 0 ? baseLabelRadius + 6 : baseLabelRadius;
              // For top skill, shift to the right to avoid number 100
              const offsetX = index === 0 ? 10 : 0;
              const x = center + Math.cos(angle) * labelRadius + offsetX;
              const y = center + Math.sin(angle) * labelRadius;
              return (
                <text
                  key={skill.name}
                  x={x}
                  y={y}
                  textAnchor="middle"
                  dominantBaseline="middle"
                  fill="#475569"
                  fontSize="11"
                  fontWeight={600}
                >
                  {skill.name}
                </text>
              );
            })}
          </svg>
          <div className="mt-4 grid grid-cols-2 gap-3">
            {skills.map((skill) => (
              <motion.div
                key={skill.name}
                className="flex items-center justify-between p-2 rounded-lg bg-slate-50"
                initial={{ opacity: 0, x: -10 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ delay: 0.3 }}
              >
                <div className="flex items-center gap-2">
                  <div
                    className="w-3 h-3 rounded-full"
                    style={{ backgroundColor: skill.color }}
                  />
                  <span className="text-sm font-medium text-slate-700">{skill.name}</span>
                </div>
                <span className="text-sm font-bold text-slate-900">{Math.min(skill.value, 100)}%</span>
              </motion.div>
            ))}
          </div>
        </div>
      )}
    </>
  );

  if (noWrapper) {
    return <div className="relative">{content}</div>;
  }

  return (
    <motion.div
      className="relative rounded-3xl p-6 bg-white border border-slate-200 shadow-lg"
      initial={{ opacity: 0, scale: 0.9 }}
      animate={{ opacity: 1, scale: 1 }}
      transition={{ duration: 0.5 }}
    >
      <h3 className="text-lg font-bold text-slate-900 mb-4 flex items-center gap-2">
        <span className="text-xl">📊</span>
        Biểu đồ Kỹ năng
      </h3>
      {content}
    </motion.div>
  );
};

export default SkillRadarChart;

