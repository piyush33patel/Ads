import { Column } from '@ant-design/plots';
import { ChartSkeleton } from '../../../components/DataSkeleton';

const CHART_HEIGHT = 440;

/**
 * Wraps the @ant-design/plots Column component and renders a skeleton
 * placeholder when loading or refetching data.
 *
 * @param {{ chartData: object[], chartConfig: object, isInitialLoading: boolean, isFetching: boolean }} props
 */
const PerformanceChart = ({ chartData, chartConfig, isInitialLoading, isFetching }) => {
  const hasData = chartData.length > 0;
  const showSkeleton = isInitialLoading || (isFetching && !hasData);

  return (
    <div style={{ width: '100%', overflow: 'hidden', position: 'relative' }}>
      {showSkeleton ? (
        <ChartSkeleton height={CHART_HEIGHT} />
      ) : hasData ? (
        <>
          <Column {...chartConfig} />
          {isFetching && (
            <div
              style={{
                position: 'absolute',
                inset: 0,
                background: 'rgba(255,255,255,0.55)',
                pointerEvents: 'none',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              <ChartSkeleton height={CHART_HEIGHT} />
            </div>
          )}
        </>
      ) : (
        <div
          style={{
            height: CHART_HEIGHT,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#999',
          }}
        >
          No data
        </div>
      )}
    </div>
  );
};

export default PerformanceChart;
