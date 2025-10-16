import numpy as np
import pandas as pd
import matplotlib.pyplot as plt

def main():
    csv_path = 'results_reported.csv'
    df_row = pd.read_csv(csv_path)

    # drow the success count
    df=df_row
    success_counts = df[df['Success']].groupby('Algorithm').size()
    plt.figure(figsize=(8, 4.5))
    plt.bar(success_counts.index, success_counts.values, color='skyblue', width=0.6)
    plt.title('Success Count by Algorithm in 20 tests')
    plt.xlabel('Algorithm', fontsize=12)
    plt.ylabel('Count of Successes')
    plt.xticks(rotation=30, ha='right')
    plt.tight_layout()
    plt.savefig('plots_reported/success_count.png')

    # drop the unreachable test cases
    df_without_unreachable = df_row[~df_row["TestCase"].isin(["ID4", "ID7"])]
    df_without_unreachable.reset_index(drop=True)


    # prepare data for draw the quality efficiency    
    group_qulity = df_without_unreachable.groupby(['TieBreaking', 'Algorithm'])[['PathLength', 'PathCost']].mean().reset_index()
    pivot_len = group_qulity.pivot(index='Algorithm', columns='TieBreaking', values='PathLength')
    pivot_cost = group_qulity.pivot(index='Algorithm', columns='TieBreaking', values='PathCost')

    # prepare data for draw the time efficiency
    group_time_efficiency = df_without_unreachable.groupby(['TieBreaking', 'Algorithm'])[['StepsCount', 'ExecutionTime(ms)']].mean().reset_index()
    pivot_steps = group_time_efficiency.pivot(index='Algorithm', columns='TieBreaking', values='StepsCount')
    pivot_time = group_time_efficiency.pivot(index='Algorithm', columns='TieBreaking', values='ExecutionTime(ms)')

    # prepare data for draw the space efficiency
    group_space_efficiency = df_without_unreachable.groupby(['TieBreaking', 'Algorithm'])[['ExploredSize', 'AverageFrontierSize', 'MaxFrontierSize']].mean().reset_index()
    pivot_explored = group_space_efficiency.pivot(index='Algorithm', columns='TieBreaking', values='ExploredSize')
    pivot_ave_frontier = group_space_efficiency.pivot(index='Algorithm', columns='TieBreaking', values='AverageFrontierSize')
    pivot_max_frontier = group_space_efficiency.pivot(index='Algorithm', columns='TieBreaking', values='MaxFrontierSize')

    algorithms = pivot_len.index.to_list()
    algorithms
    x = np.arange(len(algorithms))

    draw_plot_2v2(
        pivot_len['Tie'], "PathLength (Tie)",
        pivot_len['NoTie'], "PathLength (NoTie)",
        pivot_cost['Tie'], "PathCost (Tie)",
        pivot_cost['NoTie'], " PathCost(NoTie)",
        algorithms,
        title='Average PathLength and PathCost by Algorithm',
        xlabel='Algorithm',
        ylabel_1='Average  PathLength',
        ylabel_2='Average  PathCost',
        save_path='plots_reported/pathLength_cost.png',
    )

    draw_plot_2v2(
        pivot_steps['Tie'], "StepsCount (Tie)",
        pivot_steps['NoTie'], "StepsCount (NoTie)",
        pivot_time['Tie'], "ExecutionTime (Tie)",
        pivot_time['NoTie'], " ExecutionTime (NoTie)",
        algorithms,
        title='Average StepsCount and ExecutionTime by Algorithm',
        xlabel='Algorithm',
        ylabel_1='Average StepsCount',
        ylabel_2='Average ExecutionTime (ms)',
        save_path='plots_reported/average_steps_count_and_execution_time.png'
    )

    draw_plot_2v3(
        pivot_ave_frontier['Tie'], "Ave FrontierSize (Tie)",
        pivot_ave_frontier['NoTie'], "Ave FrontierSize (NoTie))",
        pivot_max_frontier['Tie'], "Max FrontierSize (Tie)",
        pivot_max_frontier['NoTie'], "Max FrontierSize (NoTie)",
        pivot_explored['Tie'], "ExploredSize (Tie)",
        pivot_explored['NoTie'], "ExploredSize (NoTie)",
        algorithms,
        title='Frontier Sizes and ExploredSize by Algorithm',
        xlabel='Algorithm',
        ylabel_1='Frontier Size',
        ylabel_2='Average ExploredSize',
        save_path='plots_reported/frontier_size_explored_size.png',
    )

    print("Plots generated and saved successfully!")

def draw_plot_2v2(
        data_l1, data_l1_label,
        data_l2, data_l2_label,
        data_r1, data_r1_label,
        data_r2, data_r2_label,
        xlabels,
        title='',
        xlabel='',
        ylabel_1='',
        ylabel_2='',
        save_path='output.png',
    ):
    width = 0.35

    xs = np.arange(len(data_l1))    # locations for x-axis, [0, 1, 2, 3, 4, 5, 6]

    plt.figure(figsize=(8, 4.5))
    ax1 = plt.gca()

    ax1.set_xlabel('Algorithm', fontsize=12)
    ax1.set_xticks(xs)
    ax1.set_xticklabels(xlabels, rotation=30, ha='right', fontsize=10)

    ax1.bar(xs - width/2, data_l1, width, label=data_l1_label, color='skyblue')
    ax1.bar(xs + width/2, data_l2, width, label=data_l2_label, color='lightcoral')
    ax1.set_ylabel(ylabel_1, fontsize=12)


    ax2 = ax1.twinx()
    ax2.plot(xs - width/2, data_r1, marker='o', linestyle='-', linewidth=1.5, markersize=8, label=data_r1_label, color='steelblue')
    ax2.plot(xs + width/2, data_r2, marker='s', linestyle='--', linewidth=1.5, markersize=8, label=data_r2_label, color='firebrick')
    ax2.set_ylabel(ylabel_2, fontsize=12)


    # combine legends
    lines1, labels1 = ax1.get_legend_handles_labels()
    lines2, labels2 = ax2.get_legend_handles_labels()
    plt.legend(lines1 + lines2, labels1 + labels2, loc='upper left', fontsize=10, framealpha=0.5)

    plt.title(title)
    plt.xticks(rotation=45, ha='right')
    plt.tight_layout()
    # plt.show()
    plt.savefig(save_path)

def draw_plot_2v3(
        data_l1, data_l1_label,
        data_l2, data_l2_label,
        data_l3, data_l3_label,
        data_l4, data_l4_label,
        data_r1, data_r1_label,
        data_r2, data_r2_label,
        xlabels,
        title='',
        xlabel='',
        ylabel_1='',
        ylabel_2='',
        save_path='plots_reported.png',
    ):
    width = 0.2

    xs = np.arange(len(data_l1))    # locations for x-axis, [0, 1, 2, 3, 4, 5, 6]

    plt.figure(figsize=(8, 4.5))
    ax1 = plt.gca()

    ax1.set_xlabel('Algorithm', fontsize=12)
    ax1.set_xticks(xs)
    ax1.set_xticklabels(xlabels, rotation=30, ha='right', fontsize=10)

    ax1.bar(xs - width*1.5, data_l1, width, label=data_l1_label, color='skyblue')
    ax1.bar(xs - width/2, data_l2, width, label=data_l2_label, color='lightcoral')
    ax1.bar(xs + width/2, data_l3, width, label=data_l3_label, color='cornflowerblue')
    ax1.bar(xs + width*1.5, data_l4, width, label=data_l4_label, color='tomato')

    ax1.set_ylabel(ylabel_1, fontsize=12)


    ax2 = ax1.twinx()
    ax2.plot(xs - width, data_r1, marker='o', linestyle='-', linewidth=1.5, markersize=8, label=data_r1_label, color='steelblue')
    ax2.plot(xs + width, data_r2, marker='s', linestyle='--', linewidth=1.5, markersize=8, label=data_r2_label, color='firebrick')
    ax2.set_ylabel(ylabel_2, fontsize=12)


    # combine legends
    lines1, labels1 = ax1.get_legend_handles_labels()
    lines2, labels2 = ax2.get_legend_handles_labels()
    plt.legend(lines1 + lines2, labels1 + labels2, loc='upper left', fontsize=10, framealpha=0.3)

    plt.title(title)
    plt.xticks(rotation=45, ha='right')
    plt.tight_layout()
    # plt.show()
    plt.savefig(save_path)


if __name__ == '__main__':
    main()