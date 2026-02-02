import React, {useState} from 'react';
import {Card, Badge, Form, Button} from 'react-bootstrap';
import type {MenuItem} from '../../types/MenuItem';
import './MenuList.css';

type MenuListProps = {
    items: MenuItem[]; setItems: React.Dispatch<React.SetStateAction<MenuItem[]>>;
};

const MenuList: React.FC<MenuListProps> = ({items, setItems}) => {

    // Toggle item availability
    const toggleAvailability = (id: string) => {
        setItems((prev) => prev.map((i) => i.id === id ? {...i, available: !i.available} : i));
    };

    // Delete item
    const deleteItem = (id: string) => {
        setItems((prev) => prev.filter((i) => i.id !== id));
    };

    // Edit item properties (name, price)
    const editItem = (id: string, patch: Partial<MenuItem>) => {
        setItems((prev) => prev.map((i) => (i.id === id ? {...i, ...patch} : i)));
    };

    // Inline editable input for name/price
    const InlineEdit = ({
                            value, onSave, type = 'text',
                        }: {
        value: string | number; onSave: (v: string) => void; type?: 'text' | 'number';
    }) => {
        const [temp, setTemp] = useState(value);

        return (<Form.Control
            size="sm"
            type={type}
            value={temp}
            onChange={(e) => setTemp(e.target.value)}
            onBlur={() => onSave(String(temp))}
            onKeyDown={(e) => e.key === 'Enter' && onSave(String(temp))}
        />);
    };

    return (<div className="menu-list">
        {items.map((item) => (<div key={item.id} className="menu-item-card">
            <Card>
                <Card.Body>
                    {/* Top row: name + availability badge */}
                    <div className="d-flex justify-content-between mb-2">
                        <InlineEdit
                            value={item.name}
                            onSave={(v) => editItem(item.id, {name: v})}
                        />
                        <Badge bg={item.available ? 'success' : 'secondary'}>
                            {item.available ? 'Available' : 'Unavailable'}
                        </Badge>
                    </div>

                    {/* Description row */}
                    <div className="mb-2 fw-bold">
                        <InlineEdit value={item.description || ''}
                                    onSave={(v => editItem(item.id, {description: v}))}
                        />
                    </div>

                    {/* Price row */}
                    <div className="mb-2">
                        £{' '}
                        <InlineEdit
                            type="number"
                            value={item.price}
                            onSave={(v) => editItem(item.id, {price: Number(v)})}
                        />
                    </div>

                    {/* Toggle availability switch */}
                    <div className="d-flex align-items-center justify-content-between">
                        <Form.Check
                            type="switch"
                            label="Available"
                            checked={item.available}
                            onChange={() => toggleAvailability(item.id)}
                        />

                        {/* Delete Item Button */}
                        <Button variant="danger"
                                size="sm"
                                onClick={() => {
                                    if (window.confirm(`Delete "${item.name}"? This cannot be undone.`)) {
                                        deleteItem(item.id);
                                    }
                                }}
                                aria-label={'Delete ${item.name}'}> Delete </Button>
                    </div>
                </Card.Body>
            </Card>
        </div>))}
    </div>);
};

export default MenuList;
