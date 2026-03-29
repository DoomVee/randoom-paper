# Notes

## Minecraft Kinematics

If we set:
$$
v_x = v_y = 3\frac{m}{t}
$$
and measure the distance that the player is propelled on a flat surface,
we measure a $\Delta x = 21.66 - 0.5 = 21.16$ meters.

However, if we set:
$$
v_x = 3\frac{m}{t} \quad v_y = 1.5\frac{m}{t}
$$
and measure the distance that the player is propelled on a flat surface,
we measure a $\Delta x = 21.156 - 0.5 = 20.656$ meters.

Considering that the flight takes about 3-4 seconds.
I am very doubtful that the velocity is in ticks, otherwise,
given there's no horizontal deceleration, we'd be traveling for:
$\frac{21.16}{3} \approx 7.05\overline{6}t$, which is much less than a second.

We can set exact velocities (in whatever unit they are being set)
and measure exact distances.

This gives us the following table:

| ${}_{v_x}\backslash{}^{v_y}$ | $32\frac{m}{t}$ | $20\frac{m}{t}$ | $5\frac{m}{t}$ | $3\frac{m}{t}$ | $1.5\frac{m}{t}$ | $1\frac{m}{t}$ | $0.5\frac{m}{t}$ | $0.25\frac{m}{t}$ | $0.1\frac{m}{t}$ | $0\frac{m}{t}$ |
|------------------------------|-----------------|-----------------|----------------|----------------|------------------|----------------|------------------|-------------------|------------------|----------------|
| $3\frac{m}{t}$               | $21.16m$        | $21.16m$        | $21.16m$       | $21.16m$       | $20.66m$         | $19.18m$       | $16.91m$         | $13.65m$          | $10.20m$         | $7.92m$        |
| $1.5\frac{m}{t}$             |                 |                 | $10.57m$       | $10.57m$       | $10.33m$         |                |                  |                   |                  | $3.95m$        |
| $1\frac{m}{t}$               |                 |                 | $7.036m$       | $7.04m$        | $6.88m$          |                |                  |                   |                  | $2.64m$        |
| $0\frac{m}{t}$               |                 |                 | $0m$           | $0m$           | $0m$             |                |                  |                   |                  | $0m$           |

From this we can see the linear relationship $v_x \sim \Delta x$.
The table values can be described by: $\Delta x \approx 7.04v_x$ for $v_y = 3\frac{m}{t}$.

These experiments also confirm an observation from the
[Minecraft Wiki](https://minecraft.wiki/w/Entity#Motion) regarding the
Terminal Velocity of a Player: $3.92\frac{m}{t}$ is the terminal velocity.

The closest combination of velocities just before the "visible cap", that I have measured gotta be:
$$
v_x = 3\frac{m}{t}, v_y = 1.5\frac{m}{t}, \Rightarrow v = \begin{pmatrix}3\\1.5\\0\end{pmatrix} \Rightarrow |v| = \sqrt{3^2 + 1.5^2} \approx 3.35 \frac{m}{t} < 3.92 \frac{m}{t}
$$

For the implementation, I assume that vectors are simply "trimmed" to satisfy the terminal velocity.

The gravity is also noted in that same article as $g = -0.08 \frac{m}{t^2}$.
If we use that value for computing the point at which we reach the peak, we get:
$$
\begin{align*}
    v_{y,0} &= gt\\
    t &= \frac{v_{y,0}}{g} \overset{v_{y,0} = 3\frac{m}{t}}{=} \frac{3}{0.08} = 37.5t = 1s\ 17.5t\\
    s(t) &\overset{v_{x,0} = 1.5m\frac{m}{t}}{=} v_x t \Rightarrow s(2t) = 1.5\frac{m}{t}\ \cdot\ 2\ \cdot\ 37.5t = 111.5m
\end{align*}
$$

***

$$
\begin{align*}
s_x &= v_x t\\
t &= \frac{s_x}{v_x} \overset{v_x = 3\frac{m}{t}, v_{y,0} = 1.5m\frac{m}{t}}{=} \frac{20.66m}{3\frac{m}{t}} = 6.8866t
\end{align*}
$$

$$
\begin{align*}
s_y &= a_yt^2 + v_{y,0}t\\
a_y &= \frac{s_y - v_{y,0}t}{t^2}
zo\end{align*}
$$

And that seems like a very reasonable value!
